package io.kevinng.blockdata.spark.jobs

import org.apache.spark.sql.SparkSession

trait SparkJob {
  def jobName: String

  def run(spark: SparkSession, args: JobArgs): Unit

  protected def withSparkSession[T](body: SparkSession => T): T = {
    val spark = SparkSession.builder().appName(jobName).getOrCreate()
    try body(spark)
    finally spark.stop()
  }
}
