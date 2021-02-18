package io.kevinng.blockdata.ingestion.error

object DeadLetterSink {
  def serialize(record: DeadLetterRecord): String =
    s"""{"topic":"${record.topic}","dataset":"${record.dataset}","errorCode":"${record.errorCode}","message":"${record.message}","payload":${quoted(record.payload)},"receivedTimestamp":"${record.receivedTimestamp}"}"""

  private def quoted(value: String): String =
    "\"" + value.replace("\"", "\\\"") + "\""
}
