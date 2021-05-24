package io.kevinng.blockdata.spark.gold

object TransactionVelocityFeatureJobSpec {
  def main(args: Array[String]): Unit = {
    assert(TransactionVelocityFeatureJob.jobName.contains("velocity"))
  }
}
