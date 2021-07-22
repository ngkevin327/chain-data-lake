package io.kevinng.blockdata.ingestion.checkpoint

import java.time.Instant
import java.time.temporal.ChronoUnit

import io.kevinng.blockdata.ingestion.metrics.IngestionMetrics

/**
  * Audits checkpoint freshness for long-running Kafka consumers. Stale checkpoints
  * often precede silent gaps because processing continues while offsets stop advancing
  * under partial failures.
  */
object CheckpointHealthAudit {
  sealed trait Status { def code: String }
  case object Healthy extends Status { val code = "OK" }
  case object Stale extends Status { val code = "STALE_CHECKPOINT" }
  case object Unknown extends Status { val code = "UNKNOWN" }

  final case class AuditResult(
      status: Status,
      checkpointAgeMs: Long,
      notes: String
  )

  /**
    * @param lastCheckpointWallClockMs consumer-local clock millis when state was last flushed
    */
  def evaluate(
      lastCheckpointWallClockMs: Option[Long],
      maxAgeWarnMs: Long
  ): AuditResult = lastCheckpointWallClockMs match {
    case None =>
      AuditResult(Unknown, 0L, "no checkpoint timestamp recorded")
    case Some(ts) =>
      val age = math.max(0L, Instant.now().toEpochMilli - ts)
      if (age > maxAgeWarnMs)
        AuditResult(Stale, age, s"checkpoint older than ${maxAgeWarnMs}ms")
      else
        AuditResult(Healthy, age, "within threshold")
  }

  def enrichMetrics(
      base: IngestionMetrics,
      lastCheckpointWallClockMs: Option[Long],
      lastOffset: Option[Long]
  ): IngestionMetrics = {
    val age = lastCheckpointWallClockMs match {
      case None => 0L
      case Some(ts) =>
        ChronoUnit.MILLIS.between(Instant.ofEpochMilli(ts), Instant.now())
    }
    base.copy(
      checkpointAgeMs = age,
      lastCheckpointOffset = lastOffset
    )
  }

  def shouldPageOnCall(
      result: AuditResult,
      consecutiveStale: Int,
      threshold: Int
  ): Boolean =
    result.status == Stale && consecutiveStale >= threshold

  def describe(
      result: AuditResult
  ): String =
    s"checkpointHealth status=${result.status.code} ageMs=${result.checkpointAgeMs} ${result.notes}"
}
