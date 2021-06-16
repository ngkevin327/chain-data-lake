package io.kevinng.blockdata.spark.reporting

import org.apache.spark.sql.SparkSession

object GoldSilverReconciliationSpec {
  def main(args: Array[String]): Unit = {
    val spark = SparkSession.builder().master("local[1]").appName("r").getOrCreate()
    try {
      val s = spark.range(0, 5).toDF("value")
      val g = spark.range(0, 5).toDF("value")
      val r = GoldSilverReconciliation.byRowCount(s, g)
      assert(r.absDelta == 0)
    } finally spark.stop()
  }
}
