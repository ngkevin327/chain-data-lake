package io.kevinng.blockdata.core.manifest

object ManifestCatalog {
  private val datasets = List("transactions")

  def availableDatasets: List[String] = datasets

  def loadAll(): List[DatasetManifest] =
    datasets.map(ManifestReader.load)
}
