package io.kevinng.blockdata.ingestion.parser

object EthereumTransactionParserSpec {
  def main(args: Array[String]): Unit = {
    val raw =
      """{"chain":"ethereum","dataset":"transactions","hash":"0xtxhash01","blockNumber":11700001,"timestamp":"2021-02-01T14:32:11Z"}"""
    val envelope = EthereumTransactionParser.parse(raw, "2021-02-24T16:40:00Z")
    assert(envelope.dataset == "transactions")
    assert(envelope.eventId.contains("11700001"))
  }
}
