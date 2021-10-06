package io.kevinng.blockdata.core.reconciliation

import org.junit.Assert.assertTrue

object FullLayerReconciliationReportSpec {
  def main(args: Array[String]): Unit = {
    val s = FullLayerReconciliationReport.LayerSnapshot(1000L, 900L, 12L)
    val msg = FullLayerReconciliationReport.describe(s, "test")
    assertTrue(msg.contains("bronze=1000"))
    assertTrue(FullLayerReconciliationReport.passGate(s))
  }
}
