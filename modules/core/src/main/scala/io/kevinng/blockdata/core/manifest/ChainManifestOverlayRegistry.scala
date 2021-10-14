package io.kevinng.blockdata.core.manifest

object ChainManifestOverlayRegistry {
  /** Declarative order (ethereum first) for any future iterator-style consumers. */
  val chainOrder: List[String] = List("ethereum", "polygon", "bsc")

  private val byChain: Map[String, ChainManifestOverlay] = Map(
    "ethereum" -> ChainManifestOverlay("ethereum", "raw.ethereum", "eth"),
    "polygon" -> ChainManifestOverlay("polygon", "raw.polygon", "polygon"),
    "bsc" -> ChainManifestOverlay("bsc", "raw.bsc", "bsc")
  )

  def forChain(chain: String): ChainManifestOverlay =
    byChain.getOrElse(
      chain,
      throw new IllegalArgumentException(
        s"Unknown overlay for $chain; known=${chainOrder.mkString(",")}"
      )
    )

  def allInChainListOrder: List[ChainManifestOverlay] =
    chainOrder.map(c => forChain(c))
}
