package io.kevinng.blockdata.ingestion.checkpoint

import io.kevinng.blockdata.ingestion.metrics.IngestionMetrics

object CheckpointHealthAuditSpec {
  def main(args: Array[String]): Unit = {
    val r = CheckpointHealthAudit.evaluate(Some(System.currentTimeMillis()), maxAgeWarnMs = 999999999L)
    assert(r.status == CheckpointHealthAudit.Healthy)
    val old = CheckpointHealthAudit.evaluate(Some(0L), maxAgeWarnMs = 1L)
    assert(old.status == CheckpointHealthAudit.Stale)
    val m = IngestionMetrics("t", 1, 0L)
    val e = CheckpointHealthAudit.enrichMetrics(m, Some(System.currentTimeMillis()), Some(42L))
    assert(e.checkpointAgeMs >= 0L)
    assert(CheckpointHealthAudit.shouldPageOnCall(old, consecutiveStale = 3, threshold = 2))
    assert(CheckpointHealthAudit.describe(r).contains("OK"))
  }
}
