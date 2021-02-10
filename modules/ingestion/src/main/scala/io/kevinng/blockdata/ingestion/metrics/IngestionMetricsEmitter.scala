package io.kevinng.blockdata.ingestion.metrics

import io.kevinng.blockdata.core.logging.{JobLogger, RunContext}

object IngestionMetricsEmitter {
  def emit(metrics: IngestionMetrics, context: RunContext): Unit = {
    JobLogger.info(context, s"topic=${metrics.topic} batchSize=${metrics.batchSize} consumerLag=${metrics.consumerLag}")
  }
}
