package io.kevinng.blockdata.core.aws

object DatasetPathBuilder {
  def rawDatasetRoot(locator: S3PathLocator, chain: String, dataset: String): String =
    s"${locator.rawRoot}/chain=$chain/dataset=$dataset"

  def bronzeDatasetRoot(locator: S3PathLocator, chain: String, dataset: String): String =
    s"${locator.bronzeRoot}/chain=$chain/dataset=$dataset"

  def silverDatasetRoot(locator: S3PathLocator, chain: String, dataset: String): String =
    s"${locator.silverRoot}/chain=$chain/dataset=$dataset"

  def checkpointDatasetRoot(locator: S3PathLocator, chain: String, dataset: String): String =
    s"${locator.checkpointRoot}/chain=$chain/dataset=$dataset"

  def replayDatasetRoot(locator: S3PathLocator, chain: String, dataset: String): String =
    s"${locator.replayRoot}/chain=$chain/dataset=$dataset"

  def deadLetterDatasetRoot(locator: S3PathLocator, chain: String, dataset: String): String =
    s"${locator.deadLetterRoot}/chain=$chain/dataset=$dataset"
}
