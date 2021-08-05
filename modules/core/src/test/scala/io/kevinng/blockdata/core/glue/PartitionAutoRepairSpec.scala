package io.kevinng.blockdata.core.glue

import io.kevinng.blockdata.core.glue.GlueTableDefinition
import io.kevinng.blockdata.core.logging.RunContext

object PartitionAutoRepairSpec {
  def main(args: Array[String]): Unit = {
    val t = GlueTableDefinition("db1", "bronze_t", "s3://b/p", List("ds", "chain"))
    val s = PartitionAutoRepair.buildRepairPlan(t, List("ds=2021-01-01", "chain=ethereum"))
    assert(s.contains("REPAIR") && s.contains("bronze_t"))
    val post = PartitionAutoRepair.afterReplay("t", "db1", List("a", "b"))
    assert(post.contains("POST_REPLAY_REPAIR") && post.contains("a,b") || post.contains("b,a"))
    val sched1 = PartitionAutoRepair.shouldScheduleRepair(0L, 60_000L, 120_000L)
    assert(sched1)
    val sched0 = PartitionAutoRepair.shouldScheduleRepair(100L, 60_000L, 50_000L)
    assert(!sched0)
    val sum = PartitionAutoRepair.shortSummary("x.y", List("c=1"))
    assert(sum.contains("x.y"))
    PartitionAutoRepair.logPlan(RunContext("j", "c", "d", None, None), s)
  }
}
