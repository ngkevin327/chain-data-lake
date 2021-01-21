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
}
