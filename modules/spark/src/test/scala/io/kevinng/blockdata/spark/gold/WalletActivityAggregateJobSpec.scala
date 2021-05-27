package io.kevinng.blockdata.spark.gold

object WalletActivityAggregateJobSpec {
  def main(args: Array[String]): Unit = {
    assert(WalletActivityAggregateJob.jobName == "wallet-activity-aggregate-job")
  }
}
