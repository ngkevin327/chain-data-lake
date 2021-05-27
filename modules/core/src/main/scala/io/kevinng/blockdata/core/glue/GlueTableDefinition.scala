package io.kevinng.blockdata.core.glue

final case class GlueTableDefinition(
  database: String,
  tableName: String,
  location: String,
  partitionKeys: List[String],
  tableProperties: Map[String, String] = Map.empty
)
