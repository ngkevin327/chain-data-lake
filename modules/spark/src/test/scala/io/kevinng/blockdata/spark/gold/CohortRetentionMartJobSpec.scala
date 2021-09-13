package io.kevinng.blockdata.spark.gold

import io.kevinng.blockdata.spark.jobs.JobArgs

object CohortRetentionMartJobSpec {
  def main(args: Array[String]): Unit = {
    val a = Array(
      "--chain",
      "ethereum",
      "--dataset",
      "cohort_mart",
      "--start-date",
      "2021-09-13",
      "--end-date",
      "2021-09-13"
    )
    val p = JobArgs.parse(a)
    val s = new org.apache.spark.sql.SparkSession.Builder()
      .appName("cohort")
      .master("local[1]")
      .getOrCreate()
    try {
      val w = SharedGoldEventWindow.fromJobArgs(p)
      val df = CohortRetentionMartJob.build(s, "ethereum", w.asOfEventDay)
      assert(df.count() > 0L)
    } finally s.stop()
  }
}
