package io.kevinng.blockdata.ingestion.consumer

object RawLandingService {
  def groupByTopic(records: List[RawBatch]): Map[String, List[RawBatch]] =
    records.groupBy(_.topic)
}
