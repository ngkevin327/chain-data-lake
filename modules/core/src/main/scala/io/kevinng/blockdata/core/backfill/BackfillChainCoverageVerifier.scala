package io.kevinng.blockdata.core.backfill

import java.time.LocalDate

/**
  * Verifies that historical backfill chunks cover a contiguous [minDs, maxDs] window
  * for each (chain, dataset) pair, given completion markers in sorted order.
  */
object BackfillChainCoverageVerifier {
  def parse(ds: String): LocalDate = LocalDate.parse(ds, java.time.format.DateTimeFormatter.ISO_DATE)
  final case class CoverageResult(
      chain: String,
      dataset: String,
      minDs: String,
      maxDs: String,
      daysExpected: Int,
      daysCovered: Int
  ) {
    def isComplete: Boolean = daysCovered >= daysExpected
  }

  def daysInclusive(minDs: String, maxDs: String): Int = {
    val a = parse(minDs)
    val b = parse(maxDs)
    (b.toEpochDay - a.toEpochDay + 1).toInt
  }

  def verifyWindow(
      chain: String,
      dataset: String,
      minDs: String,
      maxDs: String,
      completedSlices: List[(String, String)]
  ): CoverageResult = {
    val a0 = parse(minDs).toEpochDay
    val b0 = parse(maxDs).toEpochDay
    val set = scala.collection.mutable.Set[Long]()
    completedSlices.foreach { case (s, e) =>
      var d = parse(s)
      val endD = parse(e)
      while (!d.isAfter(endD)) {
        val t = d.toEpochDay
        if (t >= a0 && t <= b0) { set += t }
        d = d.plusDays(1)
      }
    }
    CoverageResult(
      chain = chain,
      dataset = dataset,
      minDs = minDs,
      maxDs = maxDs,
      daysExpected = (b0 - a0 + 1).toInt,
      daysCovered = set.size
    )
  }

  def describe(r: CoverageResult): String = {
    val s =
      s"backfill-coverage chain=${r.chain} dataset=${r.dataset} " +
        s"window=[${r.minDs},${r.maxDs}] expectedDays=${r.daysExpected} " +
        s"covered=${r.daysCovered} complete=${r.isComplete}"
    s
  }
}
