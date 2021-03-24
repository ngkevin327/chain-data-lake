package io.kevinng.blockdata.spark.silver

object SilverAssertions {
  def requireBusinessKeys(txHash: String, chain: String): Unit = {
    require(txHash.nonEmpty, "transaction hash is required")
    require(chain.nonEmpty, "chain is required")
  }
}
