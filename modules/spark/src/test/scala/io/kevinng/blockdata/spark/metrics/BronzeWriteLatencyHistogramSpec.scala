package io.kevinng.blockdata.spark.metrics

object BronzeWriteLatencyHistogramSpec {
  def main(args: Array[String]): Unit = {
    val s = List(
      BronzeWriteLatencyHistogram.Sample("e", "b", 10L),
      BronzeWriteLatencyHistogram.Sample("e", "b", 200L)
    )
    val a = BronzeWriteLatencyHistogram.aggregate(s)
    assert(a.length == 1)
  }
}
