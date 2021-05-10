package io.kevinng.blockdata.spark.reporting

object DatasetRowCountSnapshotSpec {
  def main(args: Array[String]): Unit = {
    val rendered = DatasetRowCountSnapshot.render(DatasetRowCountSnapshot("polygon", "token_transfers", 10L))
    assert(rendered == "polygon:token_transfers:10")
  }
}
