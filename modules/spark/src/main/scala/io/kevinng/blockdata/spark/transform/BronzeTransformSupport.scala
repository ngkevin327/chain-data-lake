package io.kevinng.blockdata.spark.transform

object BronzeTransformSupport {
  def canonicalColumns: List[String] =
    List(
      SchemaCastHelpers.stringColumn("chain"),
      SchemaCastHelpers.stringColumn("event_id"),
      SchemaCastHelpers.stringColumn("event_timestamp"),
      SchemaCastHelpers.stringColumn("payload")
    )
}
