package io.kevinng.blockdata.ingestion.checkpoint

import io.kevinng.blockdata.ingestion.consumer.CommitCoordinator

object PartialCheckpointRecoverySpec {
  def main(args: Array[String]): Unit = {
    val a = PartialCheckpointRecovery.safeNextOffset(100L, Some(10L))
    assert(a == 10L)
    val plan = CommitCoordinator.afterPartialCheckpoint("t", 0, 100L, Some(10L))
    assert(plan.nextOffset == 10L)
    val s = PartialCheckpointRecovery.explain(5L, Some(2L), 2L)
    assert(s.contains("safeNext"))
  }
}
