package io.kevinng.blockdata.spark.silver

object TokenTransferSilverJobSpec {
  def main(args: Array[String]): Unit = {
    assert(TokenTransferSilverJob.jobName == "token-transfer-silver-job")
  }
}
