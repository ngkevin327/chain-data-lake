package io.kevinng.blockdata.spark.gold

import io.kevinng.blockdata.core.athena.AthenaTableDefinition

object CuratedTableDecorator {
  def describe(
      table: AthenaTableDefinition
  ): String =
    s"table=${table.tableName} location=${table.location}"

  def withStandardLabels(
      description: String,
      owner: String
  ): String =
    s"owner=$owner $description"
}
