package io.kevinng.blockdata.spark.silver

import org.apache.spark.sql.{DataFrame, SparkSession}

/** Caches small lookup tables used in migration joins to avoid re-scan on each leg. */
object MigrationReferenceCache {
  def loadParquet(
      spark: SparkSession,
      path: String
  ): DataFrame = {
    val d = spark.read.format("parquet").load(path)
    d.cache()
  }
}
