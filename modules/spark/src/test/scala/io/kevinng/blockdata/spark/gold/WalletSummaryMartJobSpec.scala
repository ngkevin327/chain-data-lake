package io.kevinng.blockdata.spark.gold

import io.kevinng.blockdata.core.manifest.{DatasetManifest, ManifestReader}
import io.kevinng.blockdata.core.manifest.ManifestValidator
import io.kevinng.blockdata.spark.jobs.JobArgs

object WalletSummaryMartJobSpec {
  def main(args: Array[String]): Unit = {
    assert(WalletSummaryMartJob.jobName.contains("wallet"))
    val m: DatasetManifest = ManifestReader.load("wallet_summary")
    ManifestValidator.validate(m)
    val a = Array(
      "--chain",
      "ethereum",
      "--dataset",
      "wallet_summary_mart",
      "--start-date",
      "2021-08-01",
      "--end-date",
      "2021-08-01"
    )
    val p = JobArgs.parse(a)
    val s = new org.apache.spark.sql.SparkSession.Builder()
      .appName("wsm")
      .master("local[1]")
      .getOrCreate()
    try {
      val w = SharedGoldEventWindow.fromJobArgs(p)
      val df = WalletSummaryMartJob.buildSummary(s, w, "ethereum")
      val n = df.count()
      assert(n > 0L)
    } finally s.stop()
  }
}
