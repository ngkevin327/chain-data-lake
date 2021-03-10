package io.kevinng.blockdata.spark.bronze

final case class BronzeCompactionPlan(
  inputPath: String,
  outputPath: String,
  partitions: List[String],
  ingestionDatePartition: String,
  chainPartition: String
)
