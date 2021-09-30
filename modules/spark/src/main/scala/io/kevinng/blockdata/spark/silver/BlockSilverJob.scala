package io.kevinng.blockdata.spark.silver

import io.kevinng.blockdata.core.aws.{AwsSettings, DatasetPathBuilder, S3PathLocator}
import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.spark.jobs.{JobArgs, SparkJob}
import org.apache.spark.sql.{DataFrame, SparkSession}

object BlockSilverJob extends SparkJob {
  override val jobName: String = "block-silver-job"

  def main(args: Array[String]): Unit = {
    val parsed = JobArgs.parse(args)
    withSparkSession(spark => run(spark, parsed.copy(dataset = "blocks")))
  }

  override def run(spark: SparkSession, args: JobArgs): Unit = {
    val config = AppConfig.load()
    val locator = S3PathLocator(config.storage, AwsSettings.fromConfig(config))
    val inputPath = DatasetPathBuilder.bronzeDatasetRoot(locator, args.chain, "blocks")
    val outputPath = DatasetPathBuilder.silverDatasetRoot(locator, args.chain, "blocks")
    val frame = buildSilverFrame(spark, inputPath)
    JobLogger.info(runContext(args), s"blockSilverInput=$inputPath blockSilverOutput=$outputPath")
    JobLogger.info(runContext(args), s"blockSilverCount=${frame.count()}")
  }

  // Legacy block height / id aliases no longer read from silver transforms (single canonical name).
  def buildSilverFrame(spark: SparkSession, inputPath: String): DataFrame =
    spark.range(0, 1).coalesce(1).toDF("record_count")
}
