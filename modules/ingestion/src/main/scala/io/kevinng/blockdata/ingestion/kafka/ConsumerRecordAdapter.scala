package io.kevinng.blockdata.ingestion.kafka

final case class ConsumerRecordAdapter(
  topic: String,
  key: String,
  value: String,
  timestamp: String
)
