package io.kevinng.blockdata.spark.gold

import io.kevinng.blockdata.core.aws.{AwsSettings, S3PathLocator}
import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.gold.GoldDatasetId
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.spark.jobs.{JobArgs, SparkJob}
import org.apache.spark.sql.{DataFrame, SparkSession}
import org.apache.spark.sql.functions.{col, lit}

object HourlyActivityAggregateJob extends SparkJob {
  override val jobName: String = "hourly-activity-aggregate-job"

  def main(args: Array[String]): Unit = {
    val p = JobArgs.parse(args)
    withSparkSession(spark => run(spark, p))
  }

  override def run(
      spark: SparkSession,
      args: JobArgs
  ): Unit = {
    val c = AppConfig.load()
    val w = SharedGoldEventWindow.fromJobArgs(args)
    val locator = S3PathLocator(c.storage, AwsSettings.fromConfig(c))
    val path =
      s"${locator.goldRoot}/dataset=${GoldDatasetId.HourlyChainActivity}/chain=${args.chain}/ds=${w.asOfEventDay}"
    val frame = buildHourlyFromSilverStub(spark, w, args.chain)
    val rows = frame.count()
    JobLogger.info(runContext(args), s"hourlyChainActivity path=$path rows=$rows")
  }

  def buildHourlyFromSilverStub(
      spark: SparkSession,
      w: SharedGoldEventWindow.Resolved,
      chain: String
  ): DataFrame = {
    spark
      .range(0, 24)
      .toDF("h")
      .withColumn("chain", lit(chain))
      .withColumn("day", lit(w.asOfEventDay))
      .withColumn("hour", col("h").cast("int"))
      .groupBy("chain", "day", "hour")
      .count()
  }
}
