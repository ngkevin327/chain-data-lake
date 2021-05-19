package io.kevinng.blockdata.core.athena

object AthenaDdlGeneratorSpec {
  def main(args: Array[String]): Unit = {
    val ddl = AthenaDdlGenerator.createTable(
      AthenaTableDefinition(
        "blockdata_local",
        "daily_chain_activity",
        "s3://gold/daily_chain_activity",
        List("activity_count" -> "bigint"),
        List("chain" -> "string", "ds" -> "date")
      )
    )
    assert(ddl.contains("create external table"))
  }
}
