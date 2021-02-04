package io.kevinng.blockdata.ingestion.model

object RawEventEnvelopeCodec {
  def encode(envelope: RawEventEnvelope): String = {
    val headerJson = envelope.headers.map { case (k, v) => s""""$k":"$v"""" }.mkString(",")
    s"""{"chain":"${envelope.chain}","dataset":"${envelope.dataset}","source":"${envelope.source}","eventId":"${envelope.eventId}","eventTimestamp":"${envelope.eventTimestamp}","receivedTimestamp":"${envelope.receivedTimestamp}","payload":${quoted(envelope.payload)},"headers":{$headerJson}}"""
  }

  private def quoted(value: String): String =
    "\"" + value.replace("\"", "\\\"") + "\""
}
