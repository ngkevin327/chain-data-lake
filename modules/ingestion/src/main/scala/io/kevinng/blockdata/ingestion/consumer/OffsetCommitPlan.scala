package io.kevinng.blockdata.ingestion.consumer

final case class OffsetCommitPlan(
  topic: String,
  partition: Int,
  nextOffset: Long
)
