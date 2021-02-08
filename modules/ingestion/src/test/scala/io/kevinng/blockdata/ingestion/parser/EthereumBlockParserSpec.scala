package io.kevinng.blockdata.ingestion.parser

object EthereumBlockParserSpec {
  def main(args: Array[String]): Unit = {
    val raw =
      """{"chain":"ethereum","dataset":"blocks","number":11700001,"hash":"0xblockhash01","timestamp":"2021-02-01T14:32:10Z"}"""
    val envelope = EthereumBlockParser.parse(raw, "2021-02-08T18:00:00Z")
    assert(envelope.dataset == "blocks")
    assert(envelope.eventId.contains("11700001"))
    assert(envelope.eventTimestamp == "2021-02-01T14:32:10Z")

    val withoutTimestamp =
      """{"chain":"ethereum","dataset":"blocks","number":11700002,"hash":"0xblockhash02"}"""
    val fallback = EthereumBlockParser.parse(withoutTimestamp, "2021-02-08T18:01:00Z")
    assert(fallback.eventTimestamp == "2021-02-08T18:01:00Z")
  }
}
