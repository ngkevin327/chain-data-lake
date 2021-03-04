package io.kevinng.blockdata.ingestion.consumer

import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.ingestion.kafka.ConsumerRecordAdapter
import io.kevinng.blockdata.ingestion.parser.EthereumBlockParser
import io.kevinng.blockdata.ingestion.sink.RawS3SinkWriter

object RawLandingSmokeSpec {
  def main(args: Array[String]): Unit = {
    val batch = RawEventConsumer(EthereumBlockParser).consume(
      List(
        ConsumerRecordAdapter(
          topic = "raw.ethereum.blocks",
          key = "ethereum:block:11700001",
          value = """{"chain":"ethereum","dataset":"blocks","number":11700001,"hash":"0xblockhash01","timestamp":"2021-02-01T14:32:10Z"}""",
          timestamp = "2021-03-04T13:20:00Z"
        )
      )
    )
    val result = RawS3SinkWriter.write(AppConfig.load(), batch, "ethereum", "blocks", "2021-03-04T13:20:00Z")
    assert(batch.records.size == 1)
    assert(result.path.contains("chain=ethereum"))
    assert(result.path.contains("dataset=blocks"))
  }
}
