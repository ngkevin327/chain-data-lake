package io.kevinng.blockdata.core.manifest

final case class DatasetManifest(
  name: String,
  description: String,
  layer: String,
  version: Int,
  /** Explicit contract version for schema evolution, separate from marketing `version` integer. */
  schemaVersion: String,
  chains: List[String],
  partitions: List[String],
  owner: String,
  generateGoldDdl: Boolean,
  audienceTags: List[String] = List.empty
)
