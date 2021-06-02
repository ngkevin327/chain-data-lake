package io.kevinng.blockdata.core.backfill

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, StandardOpenOption}

object BackfillManifestWriter {
  def appendLog(
      path: Path,
      record: BackfillManifestRecord
  ): Path = {
    val line = record.toLine + "\n"
    val parent = path.getParent
    if (parent != null) Files.createDirectories(parent)
    Files.write(
      path,
      line.getBytes(StandardCharsets.UTF_8),
      StandardOpenOption.CREATE,
      StandardOpenOption.APPEND
    )
  }

  def writeMarker(
      path: Path,
      marker: BackfillCompletionMarker
  ): Path = {
    val line = marker.toLine + "\n"
    val parent = path.getParent
    if (parent != null) Files.createDirectories(parent)
    Files.write(
      path,
      line.getBytes(StandardCharsets.UTF_8),
      StandardOpenOption.CREATE,
      StandardOpenOption.TRUNCATE_EXISTING
    )
  }
}
