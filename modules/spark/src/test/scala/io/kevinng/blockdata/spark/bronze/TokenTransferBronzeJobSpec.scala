package io.kevinng.blockdata.spark.bronze

object TokenTransferBronzeJobSpec {
  def main(args: Array[String]): Unit = {
    assert(TokenTransferBronzeJob.jobName.contains("token-transfer"))
  }
}
