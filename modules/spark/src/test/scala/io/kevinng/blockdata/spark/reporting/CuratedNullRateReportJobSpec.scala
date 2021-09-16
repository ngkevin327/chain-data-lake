package io.kevinng.blockdata.spark.reporting

import io.kevinng.blockdata.spark.jobs.JobArgs

object CuratedNullRateReportJobSpec {
  def main(args: Array[String]): Unit = {
    val a = Array("--chain", "ethereum", "--dataset", "transactions", "--start-date", "2021-09-16", "--end-date", "2021-09-16")
    val j = JobArgs.parse(a)
    assert(CuratedNullRateReportJob.jobName.contains("null"))
    val s = new org.apache.spark.sql.SparkSession.Builder().appName("n").master("local[1]").getOrCreate()
    try assert(CuratedNullRateReportJob.sampleNulls(s).count() > 0L) finally s.stop()
  }
}
