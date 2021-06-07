package io.kevinng.blockdata.core.manifest

final case class DatasetManifest(
  name: String,
  description: String,
  layer: String,
  version: Int,
  chains: List[String],
  partitions: List[String],
  owner: String,
  generateGoldDdl: Boolean
)
