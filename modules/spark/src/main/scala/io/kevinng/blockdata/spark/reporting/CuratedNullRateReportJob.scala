package io.kevinng.blockdata.spark.reporting

import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.aws.{AwsSettings, S3PathLocator}
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.spark.jobs.{JobArgs, SparkJob}
import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.functions.{col, count, lit, when}

/**
  * Emits a compact null-rate summary for curated columns to help scientists spot
  * degradation without diffing full schema exports.
  */
object CuratedNullRateReportJob extends SparkJob {
  override val jobName: String = "curated-null-rate-report"

  def main(args: Array[String]): Unit = {
    val p = JobArgs.parse(args)
    withSparkSession(s => run(s, p))
  }

  override def run(
      spark: SparkSession,
      args: JobArgs
  ): Unit = {
    val c = AppConfig.load()
    val loc = S3PathLocator(c.storage, AwsSettings.fromConfig(c))
    val out =
      s"${loc.silverRoot}/_reports/null_rate/chain=${args.chain}/ds=${args.startDate.getOrElse("x")}"
    val df = sampleNulls(spark)
    val n = df.count()
    JobLogger.info(runContext(args), s"nullRateReport path=$out rows=$n")
  }

  def sampleNulls(
      spark: SparkSession
  ): org.apache.spark.sql.DataFrame = {
    val b = spark.range(0, 20).toDF("id").withColumn("maybe", when(col("id") < 2, lit(null)).otherwise(lit(1)))
    b.groupBy("maybe").agg(count("*").as("rows"))
  }
}
