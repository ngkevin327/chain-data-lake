package io.kevinng.blockdata.ingestion.parser

object BscTransactionParserSpec {
  def main(args: Array[String]): Unit = {
    val raw =
      """{"chain":"bsc","dataset":"transactions","hash":"abcdef","blockNumber":7500001,"timestamp":"2021-04-26T13:20:00Z"}"""
    val envelope = BscTransactionParser.parse(raw, "2021-04-26T13:20:00Z")
    assert(envelope.chain == "bsc")
    assert(envelope.eventId.contains("7500001"))
    assert(envelope.eventId.contains("0xabcdef"))
  }
}
