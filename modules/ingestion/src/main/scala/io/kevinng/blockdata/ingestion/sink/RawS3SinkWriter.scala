package io.kevinng.blockdata.ingestion.sink

import io.kevinng.blockdata.core.aws.{AwsSettings, DatasetPathBuilder, RetryExecutor, S3PathLocator}
import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.logging.{JobLogger, RunContext}
import io.kevinng.blockdata.ingestion.consumer.RawBatch
import io.kevinng.blockdata.ingestion.error.{IngestionErrorCode, IngestionStructuredError}
import java.time.{Instant, ZoneOffset}
import java.time.format.DateTimeFormatter

final case class RawSinkResult(path: String, bytesWritten: Int)

object RawS3SinkWriter {
  private val formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd/HH").withZone(ZoneOffset.UTC)

  def write(config: AppConfig, batch: RawBatch, chain: String, dataset: String, timestamp: String): RawSinkResult = {
    val ctx = RunContext("raw-s3-sink", chain, dataset, None, None)
    try
      RetryExecutor.withRetry() {
        val locator = S3PathLocator(config.storage, AwsSettings.fromConfig(config))
        val partition = formatter.format(Instant.parse(timestamp))
        val root = DatasetPathBuilder.rawDatasetRoot(locator, chain, dataset)
        val path = s"$root/hour=$partition/part-00000.json"
        val body = RawBatchSerializer.serialize(batch)
        RawSinkResult(path = path, bytesWritten = body.getBytes("UTF-8").length)
      }
    catch {
      case t: Throwable =>
        val code = IngestionErrorCode.fromThrowable(t, IngestionErrorCode.S3ServerError)
        val err = IngestionStructuredError(code, t.getClass.getSimpleName + ": " + Option(
          t.getMessage
        ).getOrElse(""),
        topic = batch.topic, partition = 0)
        JobLogger.info(ctx, err.asLogLine)
        throw t
    }
  }
}
