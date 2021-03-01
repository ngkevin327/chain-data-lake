package io.kevinng.blockdata.ingestion.reporting

final case class IngestionRunSummary(
  chain: String,
  dataset: String,
  topic: String,
  recordCount: Int,
  sinkPath: String,
  startedAt: String,
  completedAt: String
)
