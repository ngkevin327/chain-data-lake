package io.kevinng.blockdata.core.athena

final case class AthenaTableDefinition(
  database: String,
  tableName: String,
  location: String,
  columns: List[(String, String)],
  partitions: List[(String, String)]
)
