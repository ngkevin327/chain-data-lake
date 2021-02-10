package io.kevinng.blockdata.ingestion.consumer

import io.kevinng.blockdata.ingestion.kafka.ConsumerRecordAdapter
import io.kevinng.blockdata.ingestion.parser.RawEventParser

final case class RawEventConsumer(parser: RawEventParser) {
  def consume(records: List[ConsumerRecordAdapter]): RawBatch = {
    val envelopes = records.map(record => parser.parse(record.value, record.timestamp))
    RawBatch(records.headOption.map(_.topic).getOrElse("unknown"), envelopes)
  }
}
