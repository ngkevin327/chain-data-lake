package io.kevinng.blockdata.core.athena

import io.kevinng.blockdata.core.manifest.DatasetManifest

/**
  * Pure string rendering for external table DDL, separated from generator wiring so
  * we can diff SQL in unit tests and PR automation without a database connection.
  */
object DdlTextTemplate {
  def createExternalTableSql(defn: AthenaTableDefinition): String = {
    val columnSql = defn.columns.map { case (name, kind) => s"$name $kind" }.mkString(", ")
    val partitionSql =
      defn.partitions.map { case (name, kind) => s"$name $kind" }.mkString(", ")
    s"create external table if not exists ${defn.database}.${defn.tableName} ($columnSql) partitioned by ($partitionSql) stored as parquet tblproperties ('parquet.compress'='SNAPPY') location '${defn.location}'"
  }

  def forGoldExternalTable(
      defn: AthenaTableDefinition,
      manifest: DatasetManifest
  ): String = {
    if (!manifest.generateGoldDdl) {
      s"-- gold ddl skipped for ${manifest.name}: ${GoldDdlEligibility.reason(manifest)}"
    } else
      createExternalTableSql(defn)
  }
}
