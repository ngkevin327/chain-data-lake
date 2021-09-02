package io.kevinng.blockdata.core.catalog

import io.kevinng.blockdata.core.manifest.DatasetManifest

object CatalogJsonExportSpec {
  def main(args: Array[String]): Unit = {
    val m = DatasetManifest(
      "t",
      "d",
      "gold",
      1,
      "1.0.0",
      List("ethereum"),
      List("ds"),
      "data-platform",
      true,
      List("analyst")
    )
    val s = CatalogJsonExport.renderLine(m, 6, "Data Platform")
    assert(s.contains("expected_freshness_slo_hours") && s.contains("Data Platform"))
    val h = CatalogJsonExport.expectedFreshnessSlo(1, "gold")
    assert(h >= 4)
  }
}
