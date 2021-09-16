package io.kevinng.blockdata.core.ml

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, StandardOpenOption}

/**
  * Captures the exact train/validation partition window for an ML export so teams
  * can reproduce the same snapshot later (see docs in the paired commit).
  */
final case class TrainingWindowManifest(
    modelName: String,
    trainStartDs: String,
    trainEndDs: String,
    valStartDs: String,
    valEndDs: String,
    chain: String,
    dataset: String
) {
  def toJson: String =
    s"""{
       |  "model": ${json(modelName)},
       |  "train": { "start_ds": ${json(trainStartDs)}, "end_ds": ${json(trainEndDs)} },
       |  "val":   { "start_ds": ${json(valStartDs)},  "end_ds": ${json(valEndDs)} },
       |  "chain": ${json(chain)},
       |  "dataset": ${json(dataset)}
       |}""".stripMargin

  private def json(
      s: String
  ): String =
    "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
}

object TrainingWindowManifest {
  def write(
      path: Path,
      m: TrainingWindowManifest
  ): Path = {
    if (path.getParent != null) Files.createDirectories(path.getParent)
    Files.write(path, m.toJson.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)
  }
}
