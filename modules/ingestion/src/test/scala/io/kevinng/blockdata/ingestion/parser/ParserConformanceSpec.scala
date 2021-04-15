package io.kevinng.blockdata.ingestion.parser

object ParserConformanceSpec {
  def main(args: Array[String]): Unit = {
    val ethereum =
      EthereumBlockParser.parse(
        """{"chain":"ethereum","dataset":"blocks","number":11700001,"hash":"0xblockhash01","timestamp":"2021-04-15T17:50:00Z"}""",
        "2021-04-15T17:50:00Z"
      )
    val polygon =
      PolygonBlockParser.parse(
        """{"chain":"polygon","dataset":"blocks","number":16000001,"hash":"0xpolygonblock01","timestamp":"2021-04-15T17:50:00Z"}""",
        "2021-04-15T17:50:00Z"
      )

    assert(ethereum.dataset == polygon.dataset)
    assert(ethereum.headers.keySet == polygon.headers.keySet)
    assert(ethereum.eventTimestamp.nonEmpty && polygon.eventTimestamp.nonEmpty)
  }
}
