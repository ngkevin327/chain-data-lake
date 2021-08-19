package io.kevinng.blockdata.ingestion.metrics

import io.kevinng.blockdata.core.logging.{JobLogger, RunContext}

/**
  * Publishes simple autoscaling hints (lag, batch duration) for container scale
  * controllers that watch structured logs or sidecar metrics.
  */
object AutoscalingHintEmitter {
  def emit(
      ctx: RunContext,
      lag: Long,
      batchDurationMs: Long,
      targetLag: Long
  ): Unit = {
    val scale = if (lag > targetLag * 2) "up" else if (lag < targetLag / 2) "down" else "hold"
    JobLogger.info(
      ctx,
      s"autoscalingHint lag=$lag batchDurationMs=$batchDurationMs targetLag=$targetLag hint=$scale"
    )
  }
}
