package io.kevinng.blockdata.spark.gold

import org.apache.spark.sql.{Column, DataFrame}
import org.apache.spark.sql.functions.{col, count, date_format, length, lpad, substring, when}

/**
  * Shared column derivations for wallet-oriented gold tables so that transaction and transfer
  * normalizations can feed the same mart without duplicating expression trees.
  */
object WalletActivityColumns {
  def walletPrefixN(expr: Column, n: Int = 4): Column =
    when(length(expr) > n, substring(expr, 1, n))
      .otherwise(lpad(expr, n, "0"))

  def dayKeyFromTs(ts: Column, pattern: String = "yyyy-MM-dd"): Column =
    date_format(ts, pattern)

  def withActivityCounts(
      base: DataFrame,
      addressCol: String,
      tsCol: String
  ): DataFrame = {
    val w = col(addressCol)
    val d = dayKeyFromTs(col(tsCol))
    base
      .withColumn("wallet_address", w)
      .withColumn("ds", d)
      .withColumn("wallet_prefix", walletPrefixN(w, 4))
      .groupBy("wallet_prefix", "ds", "chain")
      .agg(count("*").as("tx_count"))
  }
}
