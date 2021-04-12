package io.kevinng.blockdata.core.domain

object ChainRegistry {
  private val chains = Map(
    Chain.Ethereum.slug -> ChainMetadata.ethereum,
    Chain.Polygon.slug -> ChainMetadata.polygon,
    Chain.Bsc.slug -> ChainMetadata.bsc
  )

  def get(slug: String): ChainMetadata =
    chains.getOrElse(slug, throw new IllegalArgumentException(s"Unknown chain metadata: $slug"))

  def all: List[ChainMetadata] = chains.values.toList
}
