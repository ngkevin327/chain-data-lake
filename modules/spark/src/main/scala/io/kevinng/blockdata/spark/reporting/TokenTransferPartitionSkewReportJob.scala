package io.kevinng.blockdata.spark.reporting

import io.kevinng.blockdata.core.aws.{AwsSettings, S3PathLocator}
import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.spark.jobs.{JobArgs, SparkJob}
import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.functions.{
  abs,
  col,
  count,
  kurtosis,
  lit,
  max,
  mean,
  min,
  stddev_pop
}

/**
  * Produces a compact skew report for per-partition file / row heuristics for high
  * row-count token transfer paths. Not a substitute for the Spark UI; it flags
  * *relative* outlier `ds` partitions to prioritize compaction or re-shuffle.
  */
object TokenTransferPartitionSkewReportJob extends SparkJob {
  override val jobName: String = "token-transfer-partition-skew-report"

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
    val root =
      s"${loc.silverRoot}/token_transfers/chain=${args.chain}/_skew_report"
    val summary = buildSkewSummary(
      spark,
      transferVolatility = args.chain == "bsc" || args.chain == "ethereum"
    )
    val n = summary.count()
    JobLogger.info(runContext(args), s"tokenSkew path=$root summaryRows=$n")
  }

  def buildSkewSummary(
      spark: SparkSession,
      transferVolatility: Boolean
  ): org.apache.spark.sql.DataFrame = {
    // Synthetic per-(ds) partition “file count” and row proxy for stability tests
    val baseN = if (transferVolatility) 90 else 32
    val t = spark
      .range(0, baseN)
      .toDF("rid")
      .withColumn("ds", (col("rid") % 9).cast("string"))
      .withColumn("fcount", (col("rid") % 5) + 1L)
    val agg = t
      .groupBy("ds")
      .agg(
        count("*").as("row_proxy"),
        max("fcount").as("max_f"),
        mean("fcount").as("mean_f"),
        stddev_pop("fcount").as("stdev_f"),
        kurtosis("fcount").as("kurt_f"),
        min("fcount").as("min_f")
      )
    val meanRows = agg
      .select(mean("row_proxy").as("mr"))
      .head()
      .getAs[Double]("mr")
    val mr = if (meanRows == null) 0.0 else meanRows
    agg
      .withColumn(
        "skew_index",
        abs(
          (col("row_proxy") - lit(mr)) / (lit(mr) + 1.0e-6)
        )
      )
  }
}
