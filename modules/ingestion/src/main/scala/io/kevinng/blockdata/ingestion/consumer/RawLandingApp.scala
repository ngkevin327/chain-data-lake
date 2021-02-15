package io.kevinng.blockdata.ingestion.consumer

import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.logging.{JobLogger, RunContext, StartupReporter}
import io.kevinng.blockdata.ingestion.kafka.{ConsumerRecordAdapter, IngestionTopics}
import io.kevinng.blockdata.ingestion.metrics.{IngestionMetrics, IngestionMetricsEmitter}
import io.kevinng.blockdata.ingestion.parser.EthereumBlockParser
import io.kevinng.blockdata.ingestion.sink.RawS3SinkWriter

object RawLandingApp {
  def main(args: Array[String]): Unit = {
    val config = AppConfig.load()
    StartupReporter.emit(config, "raw-landing")

    val records = List(
      ConsumerRecordAdapter(
        topic = IngestionTopics.ethereum.blockTopic,
        key = "ethereum:block:11700001",
        value = """{"chain":"ethereum","dataset":"blocks","number":11700001,"hash":"0xblockhash01","timestamp":"2021-02-01T14:32:10Z"}""",
        timestamp = "2021-02-10T13:20:00Z"
      )
    )

    val batch = RawEventConsumer(EthereumBlockParser).consume(records)
    val context = RunContext("raw-landing", "ethereum", "blocks", None, None)
    JobLogger.info(context, s"consumed=${batch.records.size}")
    IngestionMetricsEmitter.emit(
      IngestionMetrics(batch.topic, batch.records.size, consumerLag = 0L),
      context
    )
    val sinkResult = RawS3SinkWriter.write(config, batch, "ethereum", "blocks", "2021-02-15T16:40:00Z")
    JobLogger.info(context, s"rawPath=${sinkResult.path} bytes=${sinkResult.bytesWritten}")
  }
}
