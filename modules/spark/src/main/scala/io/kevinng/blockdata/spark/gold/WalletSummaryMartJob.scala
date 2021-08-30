package io.kevinng.blockdata.spark.gold

import io.kevinng.blockdata.core.aws.{AwsSettings, S3PathLocator}
import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.gold.GoldDatasetId
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.core.manifest.{ManifestReader, ManifestValidator}
import io.kevinng.blockdata.spark.jobs.{JobArgs, SparkJob}
import org.apache.spark.sql.{DataFrame, SparkSession}
import org.apache.spark.sql.functions.lit

/**
  * Higher-level wallet rollups (balances proxy, recency) for data science. Stub
  * frame uses the same `SharedGoldEventWindow` as other marts.
  */
object WalletSummaryMartJob extends SparkJob {
  override val jobName: String = "wallet-summary-mart-job"

  def main(args: Array[String]): Unit = {
    val p = JobArgs.parse(args)
    withSparkSession(spark => run(spark, p))
  }

  override def run(
      spark: SparkSession,
      args: JobArgs
  ): Unit = {
    val c = AppConfig.load()
    val m = ManifestReader.load("wallet_summary")
    ManifestValidator.validate(m)
    val w = SharedGoldEventWindow.fromJobArgs(args)
    val loc = S3PathLocator(c.storage, AwsSettings.fromConfig(c))
    val path = s"${loc.goldRoot}/dataset=${GoldDatasetId.WalletSummary}/chain=${args.chain}/ds=${w.asOfEventDay}"
    val n = buildSummary(spark, w, args.chain).count()
    JobLogger.info(runContext(args), s"walletSummaryMart path=$path rows=$n")
  }

  def buildSummary(
      spark: SparkSession,
      w: SharedGoldEventWindow.Resolved,
      chain: String
  ): DataFrame =
    spark
      .range(0, 3)
      .toDF("wallet_id")
      .withColumn("chain", lit(chain))
      .withColumn("ds", lit(w.asOfEventDay))
      .withColumn("score", lit(1.0))
}
