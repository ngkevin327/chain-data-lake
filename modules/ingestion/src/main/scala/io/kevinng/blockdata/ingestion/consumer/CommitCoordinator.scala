package io.kevinng.blockdata.ingestion.consumer

import io.kevinng.blockdata.ingestion.checkpoint.PartialCheckpointRecovery

object CommitCoordinator {
  def afterSuccessfulWrite(topic: String, partition: Int, lastProcessedOffset: Long): OffsetCommitPlan =
    OffsetCommitPlan(
      topic = topic,
      partition = partition,
      nextOffset = lastProcessedOffset + 1L
    )

  /**
    * If a checkpoint file was only partially written, recover the last known safe
    * offset from the in-memory high watermark instead of jumping to an unsafe head.
    */
  def afterPartialCheckpoint(
      topic: String,
      partition: Int,
      highWatermark: Long,
      lastPersisted: Option[Long]
  ): OffsetCommitPlan = {
    val next = PartialCheckpointRecovery.safeNextOffset(
      highWatermark = highWatermark,
      lastPersisted = lastPersisted
    )
    OffsetCommitPlan(topic, partition, next)
  }
}
