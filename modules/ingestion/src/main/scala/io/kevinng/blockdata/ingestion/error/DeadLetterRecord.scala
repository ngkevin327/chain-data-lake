package io.kevinng.blockdata.ingestion.error

final case class DeadLetterRecord(
  topic: String,
  dataset: String,
  errorCode: String,
  message: String,
  payload: String,
  receivedTimestamp: String
)
