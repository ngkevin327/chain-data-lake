package io.kevinng.blockdata.core.schema

import io.kevinng.blockdata.core.athena.AthenaTableDefinition
import io.kevinng.blockdata.core.manifest.DatasetManifest

object SchemaSnapshotExportSpec {
  def main(args: Array[String]): Unit = {
    val m = DatasetManifest(
      "x",
      "d",
      "gold",
      2,
      "2.0.0",
      List("ethereum"),
      List("ds"),
      "t",
      generateGoldDdl = true
    )
    val t = AthenaTableDefinition(
      "db",
      "t",
      "s3://loc",
      List("a" -> "string"),
      List("ds" -> "string")
    )
    val s = SchemaSnapshotExport.render(m, t)
    assert(s.contains("\"dataset\": \"x\""))
  }
}
