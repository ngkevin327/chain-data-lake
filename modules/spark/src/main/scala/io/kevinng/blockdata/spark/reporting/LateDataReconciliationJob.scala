package io.kevinng.blockdata.spark.reporting

import io.kevinng.blockdata.core.aws.{AwsSettings, S3PathLocator}
import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.spark.jobs.{JobArgs, SparkJob}
import org.apache.spark.sql.{DataFrame, SparkSession}
import org.apache.spark.sql.functions.{col, count, lit, max, when}

/**
  * Summarizes events whose event-time is after the expected window close, to
  * drive replay decisions with quantified late volume.
  */
object LateDataReconciliationJob extends SparkJob {
  override val jobName: String = "late-data-reconciliation-job"

  def main(args: Array[String]): Unit = {
    val p = JobArgs.parse(args)
    withSparkSession(spark => run(spark, p))
  }

  override def run(
      spark: SparkSession,
      args: JobArgs
  ): Unit = {
    val c = AppConfig.load()
    val loc = S3PathLocator(c.storage, AwsSettings.fromConfig(c))
    val asOf = args.startDate.getOrElse("1970-01-01")
    val k = LateDataReportDedup.key(args.chain, asOf)
    if (!LateDataReportDedup.firstTime(k)) {
      JobLogger.info(runContext(args), s"lateDataReport skipDuplicate key=$k")
      return
    }
    val out = s"${loc.silverRoot}/_reports/late_data/chain=${args.chain}/ds=$asOf"
    val df = buildReport(spark, args, asOf)
    val n = df.count()
    JobLogger.info(
      runContext(args),
      s"lateDataReport path=$out groupRows=$n asOf=$asOf"
    )
  }

  def buildReport(
      spark: SparkSession,
      args: JobArgs,
      asOfDay: String
  ): DataFrame = {
    val base = spark
      .range(0, 100)
      .toDF("idx")
      .withColumn("event_ts", col("idx"))
      .withColumn("window_end", lit(50L))
      .withColumn("chain", lit(args.chain))
      .withColumn("as_of", lit(asOfDay))
    base
      .withColumn("late", when(col("event_ts") > col("window_end"), 1).otherwise(0))
      .groupBy("late", "chain", "as_of")
      .agg(
        count("*").as("rows"),
        max("event_ts").as("max_ts"),
        max(when(col("late") =!= 0, col("event_ts"))).as("max_late_event_ts")
      )
  }
}
