package io.kevinng.blockdata.spark.gold

import io.kevinng.blockdata.core.aws.{AwsSettings, S3PathLocator}
import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.spark.jobs.{JobArgs, SparkJob}
import org.apache.spark.sql.{DataFrame, SparkSession}

object TransactionVelocityFeatureJob extends SparkJob {
  override val jobName: String = "transaction-velocity-feature-job"

  def main(args: Array[String]): Unit = {
    val parsed = JobArgs.parse(args)
    withSparkSession(spark => run(spark, parsed))
  }

  override def run(spark: SparkSession, args: JobArgs): Unit = {
    val config = AppConfig.load()
    val locator = S3PathLocator(config.storage, AwsSettings.fromConfig(config))
    val outputPath = s"${locator.goldRoot}/dataset=transaction_velocity_features/chain=${args.chain}/ds=${args.startDate.getOrElse("1970-01-01")}"
    val frame = buildFrame(spark)
    JobLogger.info(runContext(args), s"transactionVelocityFeatures output=$outputPath count=${frame.count()}")
  }

  def buildFrame(spark: SparkSession): DataFrame =
    spark.range(0, 1).toDF("record_count")
}
