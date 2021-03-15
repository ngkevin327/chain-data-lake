package io.kevinng.blockdata.spark.bronze

final case class BronzeRunDiagnostics(
  inputCount: Long,
  outputCount: Long,
  duplicateCount: Long
)

object BronzeRunDiagnostics {
  def fromCounts(inputCount: Long, outputCount: Long, duplicateCount: Long): BronzeRunDiagnostics =
    BronzeRunDiagnostics(inputCount, outputCount, duplicateCount)
}
