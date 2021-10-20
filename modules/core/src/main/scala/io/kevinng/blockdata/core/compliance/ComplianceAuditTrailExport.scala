package io.kevinng.blockdata.core.compliance

import io.kevinng.blockdata.core.manifest.{DatasetManifest, ManifestReader}

import java.io.{BufferedWriter, OutputStreamWriter, PrintWriter}
import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, StandardOpenOption}
import java.time.Instant
import java.time.format.DateTimeFormatter

/**
  * Archives a point-in-time bundle of the dataset manifest line, schema history
  * tail, and a short header into a **single JSONL** file suitable for compliance
  * handover (not optimized for ad-hoc query).
  */
object ComplianceAuditTrailExport {
  final case class Row(
      ts: String,
      dataset: String,
      lineKind: String,
      payload: String
  ) {
    def toJson: String = {
      val p = payload.replace("\\", "\\\\").replace("\"", "\\\"")
      s"""{"ts":"$ts","dataset":"$dataset","kind":"$lineKind","payload":"$p"}"""
    }
  }

  def exportBundle(
      manifest: DatasetManifest
  ): List[Row] = {
    val ts = DateTimeFormatter.ISO_INSTANT.format(Instant.now())
    val head: List[Row] = List(
      Row(
        ts,
        manifest.name,
        "manifest",
        s"name=${manifest.name} layer=${manifest.layer} v=${manifest.version} schemaVersion=${manifest.schemaVersion} owner=${manifest.owner}"
      )
    )
    val history =
      ManifestReader
        .loadSchemaHistoryLines(manifest.name)
        .zipWithIndex
        .map { case (l, i) => Row(ts, manifest.name, s"history($i)", l) }
    head ++ history
  }

  def renderJsonL(rows: List[Row]): String =
    rows.map(_.toJson).mkString("\n") + "\n"

  def writeJsonL(path: Path, text: String): Path = {
    if (path.getParent != null) Files.createDirectories(path.getParent)
    val os = Files.newOutputStream(
      path,
      StandardOpenOption.CREATE,
      StandardOpenOption.TRUNCATE_EXISTING
    )
    val w = new PrintWriter(
      new BufferedWriter(new OutputStreamWriter(os, StandardCharsets.UTF_8))
    )
    try w.append(text)
    finally w.close()
    path
  }

  def describeRun(
      manifest: DatasetManifest,
      rowCount: Int
  ): String =
    s"audit-trail dataset=${manifest.name} jsonlRows=$rowCount schemaVersion=${manifest.schemaVersion}"
}
