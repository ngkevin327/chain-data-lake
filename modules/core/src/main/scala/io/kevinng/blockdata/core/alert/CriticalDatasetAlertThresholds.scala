package io.kevinng.blockdata.core.alert

/**
  * Stricter lag and error-rate thresholds for high-value datasets (e.g. mainnet
  * transactions) versus experimental chains.
  */
object CriticalDatasetAlertThresholds {
  private val Critical: Set[String] = Set("transactions", "token_transfers")

  def isCritical(
      dataset: String
  ): Boolean =
    Critical.contains(dataset)

  def maxLagMessages(
      dataset: String
  ): Long =
    if (isCritical(dataset)) 50_000L else 500_000L

  def minErrorFreeHours(
      dataset: String
  ): Int =
    if (isCritical(dataset)) 6 else 1

  /** Suggested minimum gap between Pager pages for the same table (minutes). */
  def pagerEchoSuppressMinutes(
      dataset: String
  ): Int =
    if (isCritical(dataset)) 20 else 45

  /** Distinguishes "warn in Slack" vs "wake someone up" in integration layers. */
  def usePagerForLag(
      dataset: String,
      lag: Long
  ): Boolean = {
    val t = maxLagMessages(dataset)
    isCritical(dataset) && lag > t
  }
}
