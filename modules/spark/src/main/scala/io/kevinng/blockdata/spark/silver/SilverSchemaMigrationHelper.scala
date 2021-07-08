package io.kevinng.blockdata.spark.silver

import org.apache.spark.sql.DataFrame
import org.apache.spark.sql.functions.col

object SilverSchemaMigrationHelper {
  def mapLegacyColumn(
      frame: DataFrame,
      from: String,
      to: String
  ): DataFrame = {
    if (frame.columns.contains(from) && from != to) frame.withColumn(to, col(from)).drop(from)
    else if (frame.columns.contains(to)) frame
    else frame
  }
}
