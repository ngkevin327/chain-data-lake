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
    val eventWindow = SharedGoldEventWindow.fromJobArgs(args)
    val ds = eventWindow.asOfEventDay
    val outputPath =
      s"${locator.goldRoot}/dataset=transaction_velocity_features/chain=${args.chain}/ds=$ds"
    val frame = buildFrame(spark, eventWindow, args.chain)
    JobLogger.info(
      runContext(args),
      s"transactionVelocityFeatures output=$outputPath count=${frame.count()} ${SharedGoldEventWindow.describe(
          eventWindow,
          args.chain
        )}"
    )
  }

  def buildFrame(
      spark: SparkSession,
      window: SharedGoldEventWindow.Resolved,
      chain: String
  ): DataFrame = {
    val asOf = SharedGoldEventWindow.latestEventDayInFrame(spark, chain, window)
    val n = {
      val c = com.typesafe.config.ConfigFactory.load().getConfig("platform.gold")
      c.getInt("feature-output-coalescence")
    }
    spark
      .range(0, 1)
      .toDF("record_count")
      .withColumn("chain_event_ds", org.apache.spark.sql.functions.lit(asOf))
      .coalesce(n)
  }
}
