package io.kevinng.blockdata.core.docsautomation

import io.kevinng.blockdata.core.manifest.DatasetManifest

object DiscoveryMarkdownGeneratorSpec {
  def main(args: Array[String]): Unit = {
    val m = DatasetManifest(
      "t",
      "desc",
      "gold",
      1,
      "1.0.0",
      List("e"),
      List("ds"),
      "o",
      true,
      List("analyst")
    )
    val s = DiscoveryMarkdownGenerator.page(m)
    assert(s.contains("null_rate") && s.contains("freshness"))
  }
}
