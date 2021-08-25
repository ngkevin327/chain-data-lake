package io.kevinng.blockdata.spark.reporting

object LateDataReportDedupSpec {
  def main(args: Array[String]): Unit = {
    LateDataReportDedup.resetForTests()
    val k = LateDataReportDedup.key("eth", "2021-01-01")
    assert(LateDataReportDedup.firstTime(k))
    assert(!LateDataReportDedup.firstTime(k))
    LateDataReportDedup.resetForTests()
  }
}
