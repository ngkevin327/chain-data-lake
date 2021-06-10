package io.kevinng.blockdata.core.schema

import java.nio.file.Paths

object SchemaExportPaths {
  def underWarehouse(
      root: String,
      dataset: String,
      version: Int
  ): String =
    Paths
      .get(root, "schema-exports", s"${dataset}_v$version.json")
      .toString
}
