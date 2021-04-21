package io.kevinng.blockdata.core.manifest

object ChainManifestOverlayRegistry {
  private val overlays = Map(
    "ethereum" -> ChainManifestOverlay("ethereum", "raw.ethereum", "eth"),
    "polygon" -> ChainManifestOverlay("polygon", "raw.polygon", "polygon"),
    "bsc" -> ChainManifestOverlay("bsc", "raw.bsc", "bsc")
  )

  def forChain(chain: String): ChainManifestOverlay =
    overlays.getOrElse(chain, throw new IllegalArgumentException(s"Unknown overlay for $chain"))
}
