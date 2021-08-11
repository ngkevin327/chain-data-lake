package io.kevinng.blockdata.ingestion.consumer

import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.logging.{JobLogger, RunContext, StartupReporter}
import io.kevinng.blockdata.ingestion.kafka.{ConsumerRecordAdapter, IngestionTopics}
import io.kevinng.blockdata.ingestion.metrics.{IngestionMetrics, IngestionMetricsEmitter}
import io.kevinng.blockdata.ingestion.parser.{BscTransactionParser, EthereumBlockParser, EthereumTransactionParser}
import io.kevinng.blockdata.ingestion.reporting.{IngestionRunSummary, IngestionRunSummaryWriter}
import io.kevinng.blockdata.ingestion.sink.RawS3SinkWriter

object RawLandingApp {
  def main(args: Array[String]): Unit = {
    val config = AppConfig.load()
    StartupReporter.emit(config, "raw-landing")
    ConsumerDrainMode.logState(
      io.kevinng.blockdata.core.logging.RunContext("raw-landing", "system", "drain", None, None)
    )

    val blockRecords = List(
      ConsumerRecordAdapter(
        topic = IngestionTopics.ethereumBlockTopic,
        key = "ethereum:block:11700001",
        value = """{"chain":"ethereum","dataset":"blocks","number":11700001,"hash":"0xblockhash01","timestamp":"2021-02-01T14:32:10Z"}""",
        timestamp = "2021-02-10T13:20:00Z"
      )
    )
    val transactionRecords = List(
      ConsumerRecordAdapter(
        topic = IngestionTopics.ethereumTransactionTopic,
        key = "ethereum:tx:0xtxhash01",
        value = """{"chain":"ethereum","dataset":"transactions","hash":"0xtxhash01","blockNumber":11700001,"timestamp":"2021-02-01T14:32:11Z"}""",
        timestamp = "2021-02-24T16:40:00Z"
      )
    )
    val bscTransactionRecords = List(
      ConsumerRecordAdapter(
        topic = IngestionTopics.bsc.transactionTopic,
        key = "bsc:tx:0xbsc01",
        value = """{"chain":"bsc","dataset":"transactions","hash":"bsc01","blockNumber":7500001,"timestamp":"2021-04-26T13:20:00Z"}""",
        timestamp = "2021-04-26T13:20:00Z"
      )
    )

    val batch = RawEventConsumer(EthereumBlockParser).consume(blockRecords)
    val txBatch = RawEventConsumer(EthereumTransactionParser).consume(transactionRecords)
    val context = RunContext("raw-landing", "ethereum", "blocks", None, None)
    JobLogger.info(context, s"consumed=${batch.records.size}")
    JobLogger.info(
      context,
      s"drainMode canPoll=${ConsumerDrainMode.canStartNewPoll} drain=${ConsumerDrainMode.isDrainRequested}"
    )
    IngestionMetricsEmitter.emit(
      IngestionMetrics(batch.topic, batch.records.size, consumerLag = 0L),
      context
    )
    val sinkResult = RawS3SinkWriter.write(config, batch, "ethereum", "blocks", "2021-02-15T16:40:00Z")
    JobLogger.info(context, s"rawPath=${sinkResult.path} bytes=${sinkResult.bytesWritten}")
    val summaryPath = IngestionRunSummaryWriter.write(
      config,
      IngestionRunSummary(
        chain = "ethereum",
        dataset = "blocks",
        topic = batch.topic,
        recordCount = batch.records.size,
        sinkPath = sinkResult.path,
        startedAt = "2021-03-01T09:40:00Z",
        completedAt = "2021-03-01T09:45:00Z"
      )
    )
    JobLogger.info(context, s"summaryPath=$summaryPath")
    val txContext = RunContext("raw-landing", "ethereum", "transactions", None, None)
    IngestionMetricsEmitter.emit(
      IngestionMetrics(txBatch.topic, txBatch.records.size, consumerLag = 0L),
      txContext
    )
    val bscBatch = RawEventConsumer(BscTransactionParser).consume(bscTransactionRecords)
    IngestionMetricsEmitter.emit(
      IngestionMetrics(bscBatch.topic, bscBatch.records.size, consumerLag = 0L),
      RunContext("raw-landing", "bsc", "transactions", None, None)
    )
  }
}
