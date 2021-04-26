package io.kevinng.blockdata.ingestion.parser

import io.kevinng.blockdata.ingestion.model.{RawEventEnvelope, RawEventHeaders}
import java.time.Instant

object BscTransactionParser extends RawEventParser {
  override val dataset: String = "transactions"

  override def parse(raw: String, receivedTimestamp: String): RawEventEnvelope = {
    val hash = SimpleJsonFieldExtractor.normalizeHex(SimpleJsonFieldExtractor.stringValue(raw, "hash"))
    val blockNumber = SimpleJsonFieldExtractor.numberValue(raw, "blockNumber")
    val eventTimestamp = {
      val parsed = SimpleJsonFieldExtractor.stringValue(raw, "timestamp")
      if (parsed.nonEmpty) parsed else receivedTimestamp
    }

    RawEventEnvelope(
      chain = "bsc",
      dataset = dataset,
      source = "bsc-rpc-transaction-feed",
      eventId = s"bsc:transaction:$blockNumber:$hash",
      eventTimestamp = eventTimestamp,
      receivedTimestamp = if (receivedTimestamp.nonEmpty) receivedTimestamp else Instant.now().toString,
      payload = raw,
      headers = Map(
        RawEventHeaders.SchemaVersion -> "1",
        RawEventHeaders.Producer -> "bsc-transaction-parser"
      )
    )
  }
}
