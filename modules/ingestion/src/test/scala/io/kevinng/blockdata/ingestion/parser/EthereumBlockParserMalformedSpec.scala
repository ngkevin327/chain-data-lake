package io.kevinng.blockdata.ingestion.parser

object EthereumBlockParserMalformedSpec {
  def main(args: Array[String]): Unit = {
    val missingHash =
      """{"chain":"ethereum","dataset":"blocks","number":11700003,"timestamp":"2021-02-08T18:10:00Z"}"""
    val parsedMissingHash = EthereumBlockParser.parse(missingHash, "2021-02-18T18:00:00Z")
    assert(parsedMissingHash.eventId.contains("11700003"))

    val missingTimestamp =
      """{"chain":"ethereum","dataset":"blocks","number":11700004,"hash":"0xblockhash04"}"""
    val parsedMissingTimestamp = EthereumBlockParser.parse(missingTimestamp, "2021-02-18T18:01:00Z")
    assert(parsedMissingTimestamp.eventTimestamp == "2021-02-18T18:01:00Z")

    val malformedNumber =
      """{"chain":"ethereum","dataset":"blocks","number":"bad","hash":"0xblockhash05","timestamp":"2021-02-08T18:11:00Z"}"""
    val parsedMalformedNumber = EthereumBlockParser.parse(malformedNumber, "2021-02-18T18:02:00Z")
    assert(parsedMalformedNumber.eventId.nonEmpty)
  }
}
