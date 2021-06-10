package io.kevinng.blockdata.spark.gold

object HourlyActivityAggregateJobSpec {
  def main(args: Array[String]): Unit = {
    assert(HourlyActivityAggregateJob.jobName.contains("hourly"))
  }
}
