package io.kevinng.blockdata.ingestion.consumer

object CommitCoordinator {
  def afterSuccessfulWrite(topic: String, partition: Int, lastProcessedOffset: Long): OffsetCommitPlan =
    OffsetCommitPlan(
      topic = topic,
      partition = partition,
      nextOffset = lastProcessedOffset + 1L
    )
}
