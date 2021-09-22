package io.kevinng.blockdata.core.export

object ExportReconciliationSpec {
  def main(args: Array[String]): Unit = {
    val s = ExportReconciliation.describeCheck("s3://e/pref", "t")
    assert(s.contains("reconciler"))
  }
}
