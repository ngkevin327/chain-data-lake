package io.kevinng.blockdata.spark.bronze

import io.kevinng.blockdata.core.aws.{AwsSettings, DatasetPathBuilder, S3PathLocator}
import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.spark.jobs.{JobArgs, SparkJob}
import org.apache.spark.sql.{DataFrame, SparkSession}

object TokenTransferBronzeJob extends SparkJob {
  override val jobName: String = "token-transfer-bronze-job"

  def main(args: Array[String]): Unit = {
    val parsed = JobArgs.parse(args)
    withSparkSession(spark => run(spark, parsed.copy(dataset = "token_transfers")))
  }

  override def run(spark: SparkSession, args: JobArgs): Unit = {
    val config = AppConfig.load()
    val locator = S3PathLocator(config.storage, AwsSettings.fromConfig(config))
    val inputPath = DatasetPathBuilder.rawDatasetRoot(locator, args.chain, "token_transfers")
    val outputPath = DatasetPathBuilder.bronzeDatasetRoot(locator, args.chain, "token_transfers")
    val frame = buildFrame(spark, inputPath)
    JobLogger.info(runContext(args), s"tokenTransferBronze input=$inputPath output=$outputPath count=${frame.count()}")
  }

  def buildFrame(spark: SparkSession, inputPath: String): DataFrame =
    spark.range(0, 1).toDF("record_count")
}
