package io.kevinng.blockdata.spark.reporting

final case class DatasetRowCountSnapshot(
  chain: String,
  dataset: String,
  rowCount: Long
)

object DatasetRowCountSnapshot {
  def render(snapshot: DatasetRowCountSnapshot): String =
    s"${snapshot.chain}:${snapshot.dataset}:${snapshot.rowCount}"
}
