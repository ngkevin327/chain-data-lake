package io.kevinng.blockdata.core.manifest

object ManifestCatalog {
  private val datasets = List("transactions", "token_transfers", "wallet_activity", "wallet_summary")

  def availableDatasets: List[String] = datasets

  def loadAll(): List[DatasetManifest] =
    datasets.map { name =>
      val manifest = ManifestReader.load(name)
      ManifestValidator.validate(manifest)
      manifest
    }
}
