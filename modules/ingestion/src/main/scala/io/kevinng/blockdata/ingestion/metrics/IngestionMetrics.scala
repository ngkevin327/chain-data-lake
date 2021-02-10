package io.kevinng.blockdata.ingestion.metrics

final case class IngestionMetrics(
  topic: String,
  batchSize: Int,
  consumerLag: Long
)
