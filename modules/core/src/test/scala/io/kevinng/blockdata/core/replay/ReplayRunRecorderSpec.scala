package io.kevinng.blockdata.core.replay

import java.nio.file.Files

import io.kevinng.blockdata.core.backfill.{BackfillRequest, IncrementalBackfillRunner}

object ReplayRunRecorderSpec {
  def main(args: Array[String]): Unit = {
    val tmp = Files.createTempDirectory("replay-audit")
    try {
      val req = BackfillRequest(
        "ethereum",
        "blocks",
        java.time.LocalDate.parse("2021-07-10"),
        java.time.LocalDate.parse("2021-07-10"),
        4
      )
      val chunk = IncrementalBackfillRunner.plan(req).head
      val p = ReplayRunRecorder.fromChunk(
        tmp,
        runId = "test-run",
        chunk = chunk,
        source = "unit"
      )
      assert(Files.exists(p))
    } finally {
      val _ = tmp
    }
  }
}
