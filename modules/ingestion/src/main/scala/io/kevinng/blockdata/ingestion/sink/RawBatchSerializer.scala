package io.kevinng.blockdata.ingestion.sink

import io.kevinng.blockdata.ingestion.consumer.RawBatch
import io.kevinng.blockdata.ingestion.model.RawEventEnvelopeCodec

object RawBatchSerializer {
  def serialize(batch: RawBatch): String =
    batch.records.map(RawEventEnvelopeCodec.encode).mkString("\n")
}
