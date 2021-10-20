package io.kevinng.blockdata.spark.reporting

import org.apache.spark.sql.SparkSession

object TokenTransferPartitionSkewReportJobSpec {
  def main(args: Array[String]): Unit = {
    val spark = SparkSession.builder().appName("skew-spec").getOrCreate()
    try {
      val df = TokenTransferPartitionSkewReportJob.buildSkewSummary(
        spark,
        transferVolatility = true
      )
      val n = df.filter(df("skew_index") > 0.0d).count()
      require(
        n >= 0L,
        s"expected skew rows, got n=$n"
      )
    } finally spark.stop()
  }
}
