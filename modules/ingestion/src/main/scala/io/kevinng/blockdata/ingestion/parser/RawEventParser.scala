package io.kevinng.blockdata.ingestion.parser

import io.kevinng.blockdata.ingestion.model.RawEventEnvelope

trait RawEventParser {
  def dataset: String

  def parse(raw: String, receivedTimestamp: String): RawEventEnvelope
}
