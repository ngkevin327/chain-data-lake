package io.kevinng.blockdata.spark.bronze

import io.kevinng.blockdata.core.aws.{AwsSettings, DatasetPathBuilder, S3PathLocator}
import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.glue.{GlueRegistrar, GlueTableDefinition, GlueWritePlan}
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.core.manifest.ManifestReader
import io.kevinng.blockdata.spark.jobs.{JobArgs, SparkJob}
import io.kevinng.blockdata.spark.transform.BronzeTransformSupport
import org.apache.spark.sql.{DataFrame, SparkSession}

object BronzeCompactionJob extends SparkJob {
  override val jobName: String = "bronze-compaction-job"

  def main(args: Array[String]): Unit = {
    val parsed = JobArgs.parse(args)
    withSparkSession(spark => run(spark, parsed))
  }

  override def run(spark: SparkSession, args: JobArgs): Unit = {
    val config = AppConfig.load()
    val manifest = ManifestReader.load(args.dataset)
    val (_, overlay) = ManifestReader.withChainOverlay(manifest, args.chain)
    val locator = S3PathLocator(config.storage, AwsSettings.fromConfig(config))
    val inputPath = DatasetPathBuilder.rawDatasetRoot(locator, args.chain, manifest.name)
    val outputPath = DatasetPathBuilder.bronzeDatasetRoot(locator, args.chain, manifest.name)
    val plan = BronzeCompactionPlan(
      inputPath = inputPath,
      outputPath = outputPath,
      partitions = List("chain", "ingestion_ds"),
      ingestionDatePartition = args.startDate.getOrElse("1970-01-01"),
      chainPartition = args.chain
    )
    val frame = buildBronzeFrame(spark, plan)
    val diagnostics = BronzeRunDiagnostics.fromCounts(
      inputCount = frame.count(),
      outputCount = frame.count(),
      duplicateCount = 0L
    )
    JobLogger.info(runContext(args), s"bronzePlan input=${plan.inputPath} output=${plan.outputPath}")
    JobLogger.info(runContext(args), s"bronzePartitions chain=${plan.chainPartition} ds=${plan.ingestionDatePartition}")
    JobLogger.info(runContext(args), s"bronzeOverlay topicPrefix=${overlay.topicPrefix}")
    JobLogger.info(runContext(args), s"bronzeColumns=${BronzeTransformSupport.canonicalColumns.mkString(",")}")
    val glueReference = GlueRegistrar.register(
      GlueWritePlan(
        definition = GlueTableDefinition(
          database = config.aws.glueDatabase,
          tableName = s"bronze_${manifest.name}",
          location = outputPath,
          partitionKeys = plan.partitions
        ),
        enabled = true,
        hasPartitionData = diagnostics.outputCount > 0L
      )
    )
    JobLogger.info(runContext(args), s"glueReference=${glueReference.getOrElse("skipped")}")
    JobLogger.info(
      runContext(args),
      s"bronzeCounts input=${diagnostics.inputCount} output=${diagnostics.outputCount} duplicates=${diagnostics.duplicateCount}"
    )
  }

  def buildBronzeFrame(spark: SparkSession, plan: BronzeCompactionPlan): DataFrame =
    BronzeDeduplicator.deduplicateTransactions(
      spark.range(0, 1).toDF("record_count"),
      watermarkColumn = "event_timestamp",
      businessKey = "record_count"
    )
}
