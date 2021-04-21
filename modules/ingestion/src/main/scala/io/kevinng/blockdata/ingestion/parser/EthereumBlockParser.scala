package io.kevinng.blockdata.ingestion.parser

import io.kevinng.blockdata.ingestion.model.{RawEventEnvelope, RawEventHeaders}
import java.time.Instant

object EthereumBlockParser extends RawEventParser {
  override val dataset: String = "blocks"

  override def parse(raw: String, receivedTimestamp: String): RawEventEnvelope = {
    val blockNumber = SimpleJsonFieldExtractor.numberValue(raw, "number")
    val hash = SimpleJsonFieldExtractor.normalizeHex(SimpleJsonFieldExtractor.stringValue(raw, "hash"))
    val parsedTimestamp = SimpleJsonFieldExtractor.stringValue(raw, "timestamp")
    val eventTimestamp = if (parsedTimestamp.nonEmpty) parsedTimestamp else receivedTimestamp

    RawEventEnvelope(
      chain = "ethereum",
      dataset = dataset,
      source = "rpc-block-feed",
      eventId = s"ethereum:block:$blockNumber:$hash",
      eventTimestamp = eventTimestamp,
      receivedTimestamp = if (receivedTimestamp.nonEmpty) receivedTimestamp else Instant.now().toString,
      payload = raw,
      headers = Map(
        RawEventHeaders.SchemaVersion -> "1",
        RawEventHeaders.Producer -> "ethereum-block-parser"
      )
    )
  }
}
