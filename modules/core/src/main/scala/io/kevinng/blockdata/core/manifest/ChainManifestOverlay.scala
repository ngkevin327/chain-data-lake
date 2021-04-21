package io.kevinng.blockdata.core.manifest

final case class ChainManifestOverlay(
  chain: String,
  topicPrefix: String,
  partitionPrefix: String
)
