package io.kevinng.blockdata.spark.gold

import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.gold.GoldDatasetId
import io.kevinng.blockdata.core.aws.{AwsSettings, S3PathLocator}
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.core.manifest.{ManifestReader, ManifestValidator}
import io.kevinng.blockdata.spark.jobs.{JobArgs, SparkJob}
import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.functions.lit

object CohortRetentionMartJob extends SparkJob {
  override val jobName: String = "cohort-retention-mart-job"

  def main(args: Array[String]): Unit = {
    val p = JobArgs.parse(args)
    withSparkSession(s => run(s, p))
  }

  override def run(
      spark: SparkSession,
      args: JobArgs
  ): Unit = {
    val c = AppConfig.load()
    val m = ManifestReader.load("cohort_mart")
    ManifestValidator.validate(m)
    val w = SharedGoldEventWindow.fromJobArgs(args)
    val loc = S3PathLocator(c.storage, AwsSettings.fromConfig(c))
    val p =
      s"${loc.goldRoot}/dataset=${GoldDatasetId.CohortAggregate}/chain=${args.chain}/ds=${w.asOfEventDay}"
    val n = build(spark, args.chain, w.asOfEventDay).count()
    JobLogger.info(runContext(args), s"cohortMart path=$p rows=$n")
  }

  def build(
      spark: SparkSession,
      chain: String,
      ds: String
  ): org.apache.spark.sql.DataFrame =
    spark
      .range(0, 2)
      .toDF("cohort_id")
      .withColumn("chain", lit(chain))
      .withColumn("retention_7d", lit(0.1))
      .withColumn("ds", lit(ds))
}
