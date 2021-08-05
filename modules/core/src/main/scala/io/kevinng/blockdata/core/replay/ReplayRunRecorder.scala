package io.kevinng.blockdata.core.replay

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, StandardOpenOption}
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID

import io.kevinng.blockdata.core.backfill.{
  BackfillChunk,
  BackfillManifestRecord,
  BackfillManifestWriter
}

/**
  * Writes a replay run into the same append-only backfill log format so scheduled
  * backfills, Airflow replays, and ad hoc operator runs share a single audit index.
  */
object ReplayRunRecorder {
  def recordToBackfillLog(
      logRoot: Path,
      runId: String,
      chain: String,
      dataset: String,
      fromDs: String,
      toDs: String,
      source: String
  ): Path = {
    val rec = BackfillManifestRecord(
      requestId = s"replay:$runId",
      chain = chain,
      dataset = dataset,
      fromInclusive = fromDs,
      toInclusive = toDs,
      status = s"replay-submitted $source",
      completedAt = DateTimeFormatter.ISO_INSTANT.format(Instant.now())
    )
    val path = logRoot.resolve("backfill-manifest.log")
    BackfillManifestWriter.appendLog(path, rec)
  }

  def fromChunk(
      logRoot: Path,
      runId: String,
      chunk: BackfillChunk,
      source: String
  ): Path = {
    val p = recordToBackfillLog(
      logRoot,
      runId = runId,
      chain = chunk.request.chain,
      dataset = chunk.request.dataset,
      fromDs = chunk.sliceFrom.toString,
      toDs = chunk.sliceToInclusive.toString,
      source = source
    )
    p
  }

  def newRunId(
      label: String
  ): String = {
    val u = UUID.randomUUID().toString
    s"$label-$u"
  }

  def sidecarFile(
      root: Path,
      runId: String
  ): Path = {
    val safe = runId.replaceAll("[^a-zA-Z0-9._-]+", "_")
    root.resolve("replay-runs").resolve(s"$safe.json")
  }

  def writeJsonSidecar(
      path: Path,
      body: String
  ): Path = {
    if (path.getParent != null) Files.createDirectories(path.getParent)
    Files.write(
      path,
      body.getBytes(StandardCharsets.UTF_8),
      StandardOpenOption.CREATE,
      StandardOpenOption.TRUNCATE_EXISTING
    )
  }

  /** Merges automatic Glue repair context into a replay sidecar document for post-run ops. */
  def appendAutoRepair(
      runId: String,
      table: String,
      changedPrefixes: List[String]
  ): String = {
    val p = if (changedPrefixes.isEmpty) "[]" else changedPrefixes.sorted.map(s => s""""$s"""").mkString("[", ",", "]")
    s"""{"runId":${jsonString(runId)},"autoRepair":{"table":${jsonString(table)},"prefixes":$p}}"""
  }

  private def jsonString(
      s: String
  ): String =
    "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
}
