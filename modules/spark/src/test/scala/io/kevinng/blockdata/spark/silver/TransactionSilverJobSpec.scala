package io.kevinng.blockdata.spark.silver

object TransactionSilverJobSpec {
  def main(args: Array[String]): Unit = {
    assert(TransactionSilverJob.jobName.contains("silver"))
  }
}
