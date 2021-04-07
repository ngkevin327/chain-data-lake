package io.kevinng.blockdata.spark.silver

final case class BlockSilverRecord(
  chain: String,
  blockNumber: Long,
  blockHash: String,
  parentHash: String,
  eventTimestamp: String
)
