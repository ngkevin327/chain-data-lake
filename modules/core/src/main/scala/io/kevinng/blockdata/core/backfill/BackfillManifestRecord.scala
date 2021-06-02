package io.kevinng.blockdata.core.backfill

import java.time.Instant
import java.time.format.DateTimeFormatter

/** Serialized line written next to backfill runs for operator audits. */
final case class BackfillManifestRecord(
    requestId: String,
    chain: String,
    dataset: String,
    fromInclusive: String,
    toInclusive: String,
    status: String,
    completedAt: String
) {
  def toLine: String =
    s"$requestId\t$chain\t$dataset\t$fromInclusive\t$toInclusive\t$status\t$completedAt"
}

object BackfillManifestRecord {
  def successful(
      chunk: BackfillChunk,
      requestId: String
  ): BackfillManifestRecord = {
    val r = chunk.request
    BackfillManifestRecord(
      requestId = requestId,
      chain = r.chain,
      dataset = r.dataset,
      fromInclusive = chunk.sliceFrom.toString,
      toInclusive = chunk.sliceToInclusive.toString,
      status = "completed",
      completedAt = DateTimeFormatter.ISO_INSTANT.format(Instant.now())
    )
  }
}

final case class BackfillCompletionMarker(
    key: String,
    success: Boolean
) {
  def toLine: String = s"$key success=$success"
}
