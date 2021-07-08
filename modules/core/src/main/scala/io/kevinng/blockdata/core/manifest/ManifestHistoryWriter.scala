package io.kevinng.blockdata.core.manifest

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, StandardOpenOption}
import java.time.Instant
import java.time.format.DateTimeFormatter

object ManifestHistoryWriter {
  def appendRelease(
      path: Path,
      manifest: DatasetManifest,
      label: String
  ): Path = {
    if (path.getParent != null) Files.createDirectories(path.getParent)
    val line = s"${DateTimeFormatter.ISO_INSTANT.format(Instant.now())} $label ${manifest.name} ${manifest.schemaVersion} v${manifest.version}\n"
    Files.write(
      path,
      line.getBytes(StandardCharsets.UTF_8),
      StandardOpenOption.CREATE,
      StandardOpenOption.APPEND
    )
  }
}
