package io.kevinng.blockdata.spark.bronze

final case class BronzeRecord(
  chain: String,
  dataset: String,
  eventId: String,
  eventTimestamp: String,
  payload: String
)
