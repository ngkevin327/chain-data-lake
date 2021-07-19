package io.kevinng.blockdata.core.gold

/**
  * Stable Airflow dag id for the daily gold pass; used from JVM runbooks and
  * from integration tests that assert cross-system naming without importing Python.
  */
object AirflowGoldDagId {
  val CuratedGoldDaily: String = "curated_gold_daily"

  def expectedGoldJobNames: Seq[String] =
    Seq(
      "DailyChainActivityJob",
      "HourlyActivityAggregateJob",
      "WalletActivityAggregateJob",
      "TransactionVelocityFeatureJob"
    )
}
