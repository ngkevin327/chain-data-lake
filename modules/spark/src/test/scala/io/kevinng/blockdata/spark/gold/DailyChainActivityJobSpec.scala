package io.kevinng.blockdata.spark.gold

object DailyChainActivityJobSpec {
  def main(args: Array[String]): Unit = {
    assert(DailyChainActivityJob.jobName.contains("daily-chain-activity"))
  }
}
