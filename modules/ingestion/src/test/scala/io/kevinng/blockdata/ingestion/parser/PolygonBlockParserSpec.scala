package io.kevinng.blockdata.ingestion.parser

object PolygonBlockParserSpec {
  def main(args: Array[String]): Unit = {
    val raw =
      """{"chain":"polygon","dataset":"blocks","number":16000001,"hash":"0xpolygonblock01","timestamp":"2021-04-15T13:20:00Z"}"""
    val envelope = PolygonBlockParser.parse(raw, "2021-04-15T13:20:00Z")
    assert(envelope.chain == "polygon")
    assert(envelope.eventId.contains("16000001"))
  }
}
