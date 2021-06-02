package io.kevinng.blockdata.spark.backfill

import java.nio.file.Paths

import io.kevinng.blockdata.core.backfill.{BackfillChunk, BackfillManifestRecord, BackfillManifestWriter}
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.core.logging.RunContext

/**
  * Emits a stable job label for a single backfill slice so Airflow and spark history
  * can correlate multiple submissions with the same logical backfill. Completion lines
  * are written through [[BackfillManifestWriter]] for local and containerized runs.
  */
object BackfillJobSlice {
  def label(
      jobName: String,
      ctx: RunContext,
      chunk: BackfillChunk
  ): String = {
    val s =
      s"${jobName} chain=${ctx.chain} dataset=${ctx.dataset} slice=${chunk.index}/${chunk.total} from=${chunk.sliceFrom} to=${chunk.sliceToInclusive}"
    JobLogger.info(ctx, s"backfillSlice $s")
    s
  }

  def recordSuccess(
      root: String,
      runId: String,
      chunk: BackfillChunk
  ): Unit = {
    val line = BackfillManifestRecord.successful(chunk, runId)
    val path = Paths.get(root, "backfill-manifest.log")
    BackfillManifestWriter.appendLog(path, line)
  }
}
