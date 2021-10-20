package io.kevinng.blockdata.core.compliance

import io.kevinng.blockdata.core.manifest.{DatasetManifest, ManifestReader}
import org.junit.Assert.assertTrue

object ComplianceAuditTrailExportSpec {
  def main(args: Array[String]): Unit = {
    val m: DatasetManifest = ManifestReader.load("wallet_summary")
    val rows = ComplianceAuditTrailExport.exportBundle(m)
    val t = ComplianceAuditTrailExport.renderJsonL(rows)
    val msg = ComplianceAuditTrailExport.describeRun(m, rows.length)
    assertTrue(t.contains("\"kind\":\"manifest\""))
    assertTrue(msg.contains("audit-trail"))
  }
}
