package io.kevinng.blockdata.core.aws

object DatasetPathBuilder {
  def rawDatasetRoot(locator: S3PathLocator, chain: String, dataset: String): String =
    s"${locator.rawRoot}/chain=${sanitize(chain)}/dataset=${sanitize(dataset)}"

  def bronzeDatasetRoot(locator: S3PathLocator, chain: String, dataset: String): String =
    s"${locator.bronzeRoot}/chain=${sanitize(chain)}/dataset=${sanitize(dataset)}"

  def silverDatasetRoot(locator: S3PathLocator, chain: String, dataset: String): String =
    s"${locator.silverRoot}/chain=${sanitize(chain)}/dataset=${sanitize(dataset)}"

  def checkpointDatasetRoot(locator: S3PathLocator, chain: String, dataset: String): String =
    s"${locator.checkpointRoot}/chain=$chain/dataset=$dataset"

  def replayDatasetRoot(locator: S3PathLocator, chain: String, dataset: String): String =
    s"${locator.replayRoot}/chain=$chain/dataset=$dataset"

  def deadLetterDatasetRoot(locator: S3PathLocator, chain: String, dataset: String): String =
    s"${locator.deadLetterRoot}/chain=$chain/dataset=$dataset"

  private def sanitize(value: String): String =
    value.trim.toLowerCase
}
