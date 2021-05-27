package io.kevinng.blockdata.spark.gold

import io.kevinng.blockdata.core.aws.{AwsSettings, DatasetPathBuilder, S3PathLocator}
import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.spark.jobs.{JobArgs, SparkJob}
import org.apache.spark.sql.{DataFrame, SparkSession}

object DailyChainActivityJob extends SparkJob {
  override val jobName: String = "daily-chain-activity-job"

  def main(args: Array[String]): Unit = {
    val parsed = JobArgs.parse(args)
    withSparkSession(spark => run(spark, parsed))
  }

  override def run(spark: SparkSession, args: JobArgs): Unit = {
    val config = AppConfig.load()
    val locator = S3PathLocator(config.storage, AwsSettings.fromConfig(config))
    val w = SharedGoldEventWindow.fromJobArgs(args)
    val outputPath =
      s"${locator.goldRoot}/dataset=daily_chain_activity/chain=${args.chain}/ds=${w.asOfEventDay}"
    val frame = buildFrame(spark, w, args.chain)
    JobLogger.info(
      runContext(args),
      s"dailyChainActivity output=$outputPath count=${frame.count()} ${SharedGoldEventWindow
          .describe(w, args.chain)}"
    )
  }

  def buildFrame(
      spark: SparkSession,
      w: SharedGoldEventWindow.Resolved,
      chain: String
  ): DataFrame = {
    val asOf = SharedGoldEventWindow.latestEventDayInFrame(spark, chain, w)
    spark
      .range(0, 1)
      .toDF("record_count")
      .withColumn("event_ds", org.apache.spark.sql.functions.lit(asOf))
  }
}
