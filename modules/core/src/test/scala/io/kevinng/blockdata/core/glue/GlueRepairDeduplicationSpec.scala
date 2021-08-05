package io.kevinng.blockdata.core.glue

object GlueRepairDeduplicationSpec {
  def main(args: Array[String]): Unit = {
    GlueRepairDeduplication.resetForTests()
    val k = GlueRepairDeduplication.cacheKey("db", "t", "p1")
    assert(k.contains("db.t"))
    val t0 = 1_000_000L
    val skip1 = GlueRepairDeduplication.shouldSkip(k, t0, 5_000L)
    assert(!skip1)
    val skip2 = GlueRepairDeduplication.shouldSkip(k, t0 + 100L, 5_000L)
    assert(skip2)
    val skip3 = GlueRepairDeduplication.shouldSkip(k, t0 + 6_000L, 5_000L)
    assert(!skip3)
    GlueRepairDeduplication.resetForTests()
  }
}
