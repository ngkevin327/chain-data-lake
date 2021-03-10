package io.kevinng.blockdata.spark.bronze

object BronzeCompactionJobSpec {
  def main(args: Array[String]): Unit = {
    val plan = BronzeCompactionPlan("s3://raw", "s3://bronze", List("chain", "ds"), "2021-03-10", "ethereum")
    assert(plan.partitions.contains("chain"))
    assert(plan.outputPath.contains("bronze"))
  }
}
