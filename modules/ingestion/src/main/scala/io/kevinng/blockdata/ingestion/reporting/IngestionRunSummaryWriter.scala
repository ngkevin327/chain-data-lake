package io.kevinng.blockdata.ingestion.reporting

import io.kevinng.blockdata.core.aws.{AwsSettings, DatasetPathBuilder, S3PathLocator}
import io.kevinng.blockdata.core.config.AppConfig

object IngestionRunSummaryWriter {
  def write(config: AppConfig, summary: IngestionRunSummary): String = {
    val locator = S3PathLocator(config.storage, AwsSettings.fromConfig(config))
    val root = DatasetPathBuilder.checkpointDatasetRoot(locator, summary.chain, summary.dataset)
    s"$root/run-summary-${summary.completedAt}.json"
  }
}
