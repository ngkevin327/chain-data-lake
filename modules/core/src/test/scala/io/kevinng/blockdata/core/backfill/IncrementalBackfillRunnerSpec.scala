package io.kevinng.blockdata.core.backfill

import java.time.LocalDate

object IncrementalBackfillRunnerSpec {
  def main(args: Array[String]): Unit = {
    val req = BackfillRequest(
      "ethereum",
      "transactions",
      LocalDate.parse("2021-06-01"),
      LocalDate.parse("2021-06-10"),
      maxPartitionsPerRun = 3
    )
    val p = IncrementalBackfillRunner.plan(req)
    assert(p.nonEmpty)
    assert(p.map(_.index).sorted == p.map(_.index))
    val total = p.head.total
    assert(p.forall(_.total == total))
  }
}
