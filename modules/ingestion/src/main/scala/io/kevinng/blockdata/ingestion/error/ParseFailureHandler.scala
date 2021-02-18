package io.kevinng.blockdata.ingestion.error

import io.kevinng.blockdata.ingestion.kafka.ConsumerRecordAdapter

object ParseFailureHandler {
  def toDeadLetter(record: ConsumerRecordAdapter, dataset: String, message: String): DeadLetterRecord =
    DeadLetterRecord(
      topic = record.topic,
      dataset = dataset,
      errorCode = "parse_error",
      message = message,
      payload = record.value,
      receivedTimestamp = record.timestamp
    )
}
