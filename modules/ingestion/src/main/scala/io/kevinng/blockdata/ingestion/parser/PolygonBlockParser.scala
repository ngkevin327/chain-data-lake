package io.kevinng.blockdata.ingestion.parser

import io.kevinng.blockdata.ingestion.model.{RawEventEnvelope, RawEventHeaders}
import java.time.Instant

object PolygonBlockParser extends RawEventParser {
  override val dataset: String = "blocks"

  override def parse(raw: String, receivedTimestamp: String): RawEventEnvelope = {
    val blockNumber = SimpleJsonFieldExtractor.numberValue(raw, "number")
    val hash = SimpleJsonFieldExtractor.normalizeHex(SimpleJsonFieldExtractor.stringValue(raw, "hash"))
    val eventTimestamp = {
      val parsed = SimpleJsonFieldExtractor.stringValue(raw, "timestamp")
      if (parsed.nonEmpty) parsed else receivedTimestamp
    }

    RawEventEnvelope(
      chain = "polygon",
      dataset = dataset,
      source = "polygon-rpc-block-feed",
      eventId = s"polygon:block:$blockNumber:$hash",
      eventTimestamp = eventTimestamp,
      receivedTimestamp = if (receivedTimestamp.nonEmpty) receivedTimestamp else Instant.now().toString,
      payload = raw,
      headers = Map(
        RawEventHeaders.SchemaVersion -> "1",
        RawEventHeaders.Producer -> "polygon-block-parser"
      )
    )
  }
}
