package io.kevinng.blockdata.spark.bronze

import org.apache.spark.sql.DataFrame

object BronzeDeduplicator {
  def deduplicateTransactions(frame: DataFrame, watermarkColumn: String, businessKey: String): DataFrame =
    frame.dropDuplicates(businessKey :: Nil)
}
