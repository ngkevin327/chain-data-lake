package io.kevinng.blockdata.core.athena

object AthenaDdlGenerator {
  def createTable(definition: AthenaTableDefinition): String = {
    val columnSql = definition.columns.map { case (name, kind) => s"$name $kind" }.mkString(", ")
    val partitionSql = definition.partitions.map { case (name, kind) => s"$name $kind" }.mkString(", ")
    s"create external table if not exists ${definition.database}.${definition.tableName} ($columnSql) partitioned by ($partitionSql) stored as parquet tblproperties ('parquet.compress'='SNAPPY') location '${definition.location}'"
  }
}
