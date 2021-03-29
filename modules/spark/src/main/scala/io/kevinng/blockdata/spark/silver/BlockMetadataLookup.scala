package io.kevinng.blockdata.spark.silver

final case class BlockMetadata(
  blockNumber: Long,
  blockHash: String,
  blockTimestamp: String
)

object BlockMetadataLookup {
  def forBlock(blockNumber: Long): BlockMetadata =
    BlockMetadata(
      blockNumber = blockNumber,
      blockHash = s"block-hash-$blockNumber",
      blockTimestamp = "2021-03-29T13:20:00Z"
    )
}
