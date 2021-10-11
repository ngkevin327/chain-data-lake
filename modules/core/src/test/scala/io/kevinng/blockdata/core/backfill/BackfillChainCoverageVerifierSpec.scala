package io.kevinng.blockdata.core.backfill

import org.junit.Assert.{
  assertEquals,
  assertFalse,
  assertTrue
}

object BackfillChainCoverageVerifierSpec {
  def main(args: Array[String]): Unit = {
    val r = BackfillChainCoverageVerifier.verifyWindow(
      "ethereum",
      "transactions",
      "2021-01-01",
      "2021-01-03",
      List(("2021-01-01", "2021-01-03"))
    )
    assertTrue(r.isComplete)
    assertEquals(3, r.daysCovered)
    val partial = BackfillChainCoverageVerifier.verifyWindow(
      "bsc",
      "blocks",
      "2021-01-01",
      "2021-01-05",
      List(("2021-01-01", "2021-01-02"))
    )
    assertFalse(partial.isComplete)
    val msg = BackfillChainCoverageVerifier.describe(partial)
    assertTrue(msg.contains("covered=2"))
  }
}
