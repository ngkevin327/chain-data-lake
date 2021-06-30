package io.kevinng.blockdata.core.manifest

object SchemaCompatibilityCheckerSpec {
  def main(args: Array[String]): Unit = {
    val a = DatasetManifest("t", "d", "s", 1, "1.0.0", List("c"), List("d"), "o", true)
    val b = DatasetManifest("t", "d", "s", 2, "1.1.0", List("c"), List("d"), "o", true)
    assert(SchemaCompatibilityChecker.isCompatible(Some(a), b).isRight)
  }
}
