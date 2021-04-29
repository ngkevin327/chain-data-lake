package io.kevinng.blockdata.core.manifest

object ManifestValidator {
  def validate(manifest: DatasetManifest): Unit = {
    require(manifest.name.nonEmpty, "manifest name is required")
    require(manifest.layer.nonEmpty, "manifest layer is required")
    require(manifest.partitions.nonEmpty, "manifest partitions are required")
    require(manifest.chains.nonEmpty, "manifest chains are required")
    require(manifest.owner.nonEmpty, "manifest owner is required")
  }
}
