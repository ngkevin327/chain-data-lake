package io.kevinng.blockdata.spark.silver

object CanonicalAddressFormatterSpec {
  def main(args: Array[String]): Unit = {
    assert(CanonicalAddressFormatter.normalize(" 0xABc123 ") == "0xabc123")
    assert(CanonicalAddressFormatter.normalize(null) == "")
  }
}
