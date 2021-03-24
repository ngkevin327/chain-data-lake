package io.kevinng.blockdata.spark.silver

final case class SilverRecord(
  chain: String,
  txHash: String,
  blockNumber: Long,
  fromAddress: String,
  toAddress: String,
  eventTimestamp: String,
  value: String
)
