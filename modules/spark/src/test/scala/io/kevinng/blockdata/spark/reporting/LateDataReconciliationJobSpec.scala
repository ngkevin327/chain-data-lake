package io.kevinng.blockdata.spark.reporting

import io.kevinng.blockdata.spark.jobs.JobArgs

object LateDataReconciliationJobSpec {
  def main(args: Array[String]): Unit = {
    val a = Array("--chain", "ethereum", "--dataset", "transactions", "--start-date", "2021-08-01", "--end-date", "2021-08-01")
    val j = JobArgs.parse(a)
    assert(LateDataReconciliationJob.jobName.contains("late-data"))
    // lightweight smoke: buildReport is deterministic on stub frame
    val s = new org.apache.spark.sql.SparkSession.Builder()
      .appName("ld-smoke")
      .master("local[1]")
      .getOrCreate()
    try {
      val df = LateDataReconciliationJob.buildReport(s, j, "2021-08-01")
      val c = df.count()
      assert(c > 0L)
    } finally s.stop()
  }
}
