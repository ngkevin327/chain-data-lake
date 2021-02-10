package io.kevinng.blockdata.ingestion.consumer

import io.kevinng.blockdata.ingestion.model.RawEventEnvelope

final case class RawBatch(
  topic: String,
  records: List[RawEventEnvelope]
)

object RawBatch {
  def empty(topic: String): RawBatch = RawBatch(topic, Nil)
}
