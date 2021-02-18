package io.kevinng.blockdata.ingestion.consumer

object RawLandingService {
  def groupByTopic(records: List[RawBatch]): Map[String, List[RawBatch]] =
    records.groupBy(_.topic)

  def commitPlan(topic: String, partition: Int, lastProcessedOffset: Long): OffsetCommitPlan =
    CommitCoordinator.afterSuccessfulWrite(topic, partition, lastProcessedOffset)
}
