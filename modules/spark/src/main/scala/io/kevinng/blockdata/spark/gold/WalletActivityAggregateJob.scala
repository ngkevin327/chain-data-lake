package io.kevinng.blockdata.spark.gold

import io.kevinng.blockdata.core.aws.{AwsSettings, S3PathLocator}
import io.kevinng.blockdata.core.gold.GoldDatasetId
import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.core.manifest.{ManifestReader, ManifestValidator}
import io.kevinng.blockdata.spark.jobs.{JobArgs, SparkJob}
import org.apache.spark.sql.{DataFrame, SparkSession}
import org.apache.spark.sql.functions.{col, lit}

/**
  * Aggregates normalized transaction activity into a wallet-keyed gold table for common analyst
  * questions (top active wallets, segment sizes, and daily engagement).
  */
object WalletActivityAggregateJob extends SparkJob {
  override val jobName: String = "wallet-activity-aggregate-job"

  def main(args: Array[String]): Unit = {
    val parsed = JobArgs.parse(args)
    withSparkSession(spark => run(spark, parsed))
  }

  override def run(spark: SparkSession, args: JobArgs): Unit = {
    val config = AppConfig.load()
    val manifest = ManifestReader.load("wallet_activity")
    ManifestValidator.validate(manifest)
    val _ = (manifest, config) // manifest drives future IO paths; placeholder for production wiring
    val locator = S3PathLocator(config.storage, AwsSettings.fromConfig(config))
    val eventWindow = EventTimeBackfillWindow.fromJobArgs(args)
    val outputPath =
      s"${locator.goldRoot}/dataset=${GoldDatasetId.WalletActivity}/chain=${args.chain}/ds=${eventWindow.asOfEventDay}"
    val frame = buildFrame(spark, args, eventWindow)
    JobLogger.info(
      runContext(args),
      s"walletActivityAggregate output=$outputPath rows=${frame.count()} ${EventTimeBackfillWindow
          .describe(eventWindow, args.chain)}"
    )
  }

  def buildFrame(
      spark: SparkSession,
      args: JobArgs,
      window: EventTimeBackfillWindow.Resolved
  ): DataFrame = {
    // Synthetic stand-in for silver `transactions` scan in tests and local dev
    val stub = spark
      .range(0, 8)
      .toDF("idx")
      .withColumn("from_addr", lit("0xabc"))
      .withColumn("to_addr", lit("0xdef"))
      .withColumn("chain", lit(args.chain))
      .withColumn("ts", lit(java.sql.Date.valueOf(window.asOfEventDay)))
    val fromSide = stub.select(
      col("from_addr").as("addr"),
      col("chain"),
      col("ts")
    )
    val toSide = stub.select(
      col("to_addr").as("addr"),
      col("chain"),
      col("ts")
    )
    val unioned = fromSide.unionByName(toSide)
    WalletActivityColumns.withActivityCounts(unioned, "addr", "ts")
  }
}
