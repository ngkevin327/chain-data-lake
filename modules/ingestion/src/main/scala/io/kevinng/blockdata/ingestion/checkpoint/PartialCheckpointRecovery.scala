package io.kevinng.blockdata.ingestion.checkpoint

/**
  * When checkpoint persistence is interrupted (disk full, container SIGKILL, S3
  * timeout), the next commit must not skip ahead to the in-flight high watermark
  * if that data never landed in the raw sink. This module returns a conservative
  * `nextOffset` to restart from a safe point.
  */
object PartialCheckpointRecovery {
  def safeNextOffset(
      highWatermark: Long,
      lastPersisted: Option[Long]
  ): Long = {
    val floor = lastPersisted.getOrElse(0L)
    if (highWatermark < floor) {
      // Corrupt state: do not move forward; retry from floor
      floor
    } else {
      // Default: re-process from the first uncommitted offset (floor) rather than
      // jumping to highWatermark+1 when we cannot prove all messages [floor, hw) landed.
      math.min(floor, highWatermark)
    }
  }

  def withMinimumGap(
      candidate: Long,
      minStep: Long
  ): Long =
    math.max(candidate, minStep)

  def explain(
      highWatermark: Long,
      lastPersisted: Option[Long],
      chosen: Long
  ): String = {
    val p = lastPersisted.map(_.toString).getOrElse("none")
    s"partialCheckpointRecovery highWatermark=$highWatermark lastPersisted=$p safeNext=$chosen"
  }
}
