package io.kevinng.blockdata.core.ops

/**
  * Central URLs for alert templates; keep in one object so doc and code reference
  * the same runbook slugs.
  */
object RunbookLinkRegistry {
  val Replay: String = "https://wiki.internal/data-platform/replay"
  val AwsThrottle: String = "https://wiki.internal/data-platform/aws-retry"
  val BronzeLatency: String = "https://wiki.internal/data-platform/bronze-latency"
  val OnCallPlaybook: String = "https://wiki.internal/data-platform/oncall"
  val LateDataReport: String = "https://wiki.internal/data-platform/late-data"
  val IngestionBacklog: String = "https://wiki.internal/data-platform/ingestion-backlog"
  val WalletSummary: String = "https://wiki.internal/data-platform/wallet-summary-mart"

  def all: Map[String, String] =
    Map(
      "replay" -> Replay,
      "aws-throttle" -> AwsThrottle,
      "bronze-latency" -> BronzeLatency,
      "oncall" -> OnCallPlaybook,
      "late-data" -> LateDataReport,
      "ingestion-backlog" -> IngestionBacklog,
      "wallet-summary" -> WalletSummary
    )
}
