package io.kevinng.blockdata.spark.silver

object ChainIdResolverSpec {
  def main(args: Array[String]): Unit = {
    assert(ChainIdResolver.resolve(Some(1L), 137L) == 1L)
    assert(ChainIdResolver.resolve(None, 137L) == 137L)
  }
}
