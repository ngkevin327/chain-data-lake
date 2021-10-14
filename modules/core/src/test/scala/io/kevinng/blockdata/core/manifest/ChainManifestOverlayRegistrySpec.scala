package io.kevinng.blockdata.core.manifest

import org.junit.Assert.{
  assertEquals,
  assertTrue
}

object ChainManifestOverlayRegistrySpec {
  def main(args: Array[String]): Unit = {
    val o = ChainManifestOverlayRegistry.forChain("ethereum")
    assertEquals("eth", o.partitionPrefix)
    val all = ChainManifestOverlayRegistry.allInChainListOrder
    assertTrue(all.length == 3)
  }
}
