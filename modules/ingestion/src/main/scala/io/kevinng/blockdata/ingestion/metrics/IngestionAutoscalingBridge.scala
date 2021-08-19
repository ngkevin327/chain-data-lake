package io.kevinng.blockdata.ingestion.metrics

import io.kevinng.blockdata.core.logging.RunContext

/**
  * Batches structured autoscaling lines next to the primary `IngestionMetricsEmitter`
  * call sites so we do not log hints on every sub-span inside parsers.
  */
object IngestionAutoscalingBridge {
  def afterBatch(
      context: RunContext,
      batchDurationMs: Long,
      approxLag: Long
  ): Unit =
    AutoscalingHintEmitter.emit(
      context,
      approxLag,
      batchDurationMs,
      targetLag = 10_000L
    )
}
