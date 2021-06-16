package io.kevinng.blockdata.spark.reporting

import org.apache.spark.sql.{DataFrame, SparkSession}
import org.apache.spark.sql.functions.{abs, col, sum}

/**
  * Compares row counts and key ranges between a gold aggregate and the silver
  * source to catch silent double-counts or missing joins.
  */
object GoldSilverReconciliation {
  final case class ReconciliationResult(
      silverRows: Long,
      goldRows: Long,
      absDelta: Long
  )

  def byRowCount(
      silver: DataFrame,
      gold: DataFrame
  ): ReconciliationResult = {
    val s = silver.count()
    val g = gold.count()
    ReconciliationResult(
      silverRows = s,
      goldRows = g,
      absDelta = math.abs(s - g)
    )
  }

  def groupSumDelta(
      spark: SparkSession,
      silver: DataFrame,
      gold: DataFrame,
      key: String
  ): DataFrame = {
    val s = silver.groupBy(key).agg(sum("value").as("s_sum"))
    val g = gold.groupBy(key).agg(sum("value").as("g_sum"))
    s
      .join(g, key)
      .withColumn("delta", abs(col("g_sum") - col("s_sum")))
  }

  def describe(
      r: ReconciliationResult
  ): String =
    s"silverRows=${r.silverRows} goldRows=${r.goldRows} absDelta=${r.absDelta}"
}
