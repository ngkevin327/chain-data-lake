package io.kevinng.blockdata.core.ml

import io.kevinng.blockdata.core.schema.SchemaSnapshotExport
import io.kevinng.blockdata.core.manifest.DatasetManifest
import io.kevinng.blockdata.core.athena.AthenaTableDefinition

object FeatureExportSchemaValidator {
  def compareSnapshot(
      prior: String,
      export: String
  ): Either[String, String] = {
    val a = prior.replaceAll("\\s", "")
    val b = export.replaceAll("\\s", "")
    if (a == b) Right("match")
    else Left("schema snapshot drift")
  }

  def renderForExport(
      m: DatasetManifest,
      t: AthenaTableDefinition
  ): String =
    SchemaSnapshotExport.render(m, t)
}
