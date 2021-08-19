package io.kevinng.blockdata.ingestion.metrics

import io.kevinng.blockdata.core.logging.{JobLogger, RunContext}

object IngestionMetricsEmitter {
  def emit(metrics: IngestionMetrics, context: RunContext): Unit = {
    val cp = metrics.lastCheckpointOffset.map(o => s" lastCheckpointOffset=$o").getOrElse("")
    JobLogger.info(
      context,
      s"topic=${metrics.topic} batchSize=${metrics.batchSize} consumerLag=${metrics.consumerLag} checkpointAgeMs=${metrics.checkpointAgeMs}$cp"
    )
    IngestionAutoscalingBridge.afterBatch(
      context = context,
      batchDurationMs = 150L,
      approxLag = metrics.consumerLag
    )
  }
}
