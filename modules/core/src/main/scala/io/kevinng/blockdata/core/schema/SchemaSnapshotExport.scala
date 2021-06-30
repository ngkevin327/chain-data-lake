package io.kevinng.blockdata.core.schema

import io.kevinng.blockdata.core.athena.AthenaTableDefinition
import io.kevinng.blockdata.core.manifest.DatasetManifest

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, StandardOpenOption}
import java.time.Instant
import java.time.format.DateTimeFormatter

/**
  * Writes a JSON-ish text snapshot of published contracts next to the warehouse root
  * for downstream data science and analyst consumers who track schema outside Glue.
  */
object SchemaSnapshotExport {
  def render(
      manifest: DatasetManifest,
      athena: AthenaTableDefinition
  ): String = {
    val cols = athena.columns
      .map { case (n, t) => s""""$n": "$t"""" }
      .mkString(",\n  ")
    val parts = athena.partitions
      .map { case (n, t) => s""""$n": "$t"""" }
      .mkString(",\n  ")
    s"""{
  |  "export_time": "${DateTimeFormatter.ISO_INSTANT.format(Instant.now())}",
  |  "schema_version": "${manifest.schemaVersion}",
  |  "dataset": "${manifest.name}",
  |  "layer": "${manifest.layer}",
  |  "athena": {
  |    "table": "${athena.tableName}",
  |    "location": "${athena.location}",
  |    "columns": { $cols },
  |    "partitions": { $parts }
  |  }
  |}""".stripMargin
  }

  def write(
      path: Path,
      content: String
  ): Path = {
    if (path.getParent != null) Files.createDirectories(path.getParent)
    Files.write(
      path,
      content.getBytes(StandardCharsets.UTF_8),
      StandardOpenOption.CREATE,
      StandardOpenOption.TRUNCATE_EXISTING
    )
  }
}
