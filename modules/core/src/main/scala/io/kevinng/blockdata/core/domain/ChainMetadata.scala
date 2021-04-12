package io.kevinng.blockdata.core.domain

final case class ChainMetadata(
  chain: Chain,
  displayName: String,
  blockTimeSeconds: Int,
  partitionPrefix: String
)

object ChainMetadata {
  val ethereum: ChainMetadata =
    ChainMetadata(
      chain = Chain.Ethereum,
      displayName = "Ethereum Mainnet",
      blockTimeSeconds = 13,
      partitionPrefix = "eth"
    )

  val polygon: ChainMetadata =
    ChainMetadata(
      chain = Chain.Polygon,
      displayName = "Polygon Mainnet",
      blockTimeSeconds = 2,
      partitionPrefix = "polygon"
    )

  val bsc: ChainMetadata =
    ChainMetadata(
      chain = Chain.Bsc,
      displayName = "Binance Smart Chain",
      blockTimeSeconds = 3,
      partitionPrefix = "bsc"
    )
}
