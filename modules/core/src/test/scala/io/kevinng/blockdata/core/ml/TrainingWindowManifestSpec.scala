package io.kevinng.blockdata.core.ml

import java.nio.file.Files

object TrainingWindowManifestSpec {
  def main(args: Array[String]): Unit = {
    val m = TrainingWindowManifest("m1", "2021-01-01", "2021-01-10", "2021-01-11", "2021-01-15", "ethereum", "wallet_activity")
    val p = Files.createTempFile("twm", ".json")
    try {
      TrainingWindowManifest.write(p, m)
      val t = new String(Files.readAllBytes(p), "UTF-8")
      assert(t.contains("m1") && t.contains("ethereum"))
    } finally Files.deleteIfExists(p)
  }
}
