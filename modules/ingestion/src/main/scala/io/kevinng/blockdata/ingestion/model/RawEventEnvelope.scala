package io.kevinng.blockdata.ingestion.model

final case class RawEventEnvelope(
  chain: String,
  dataset: String,
  source: String,
  eventId: String,
  eventTimestamp: String,
  receivedTimestamp: String,
  payload: String,
  headers: Map[String, String]
)
