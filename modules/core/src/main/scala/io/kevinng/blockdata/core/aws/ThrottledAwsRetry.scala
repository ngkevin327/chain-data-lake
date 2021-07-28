package io.kevinng.blockdata.core.aws

import com.typesafe.config.Config

import scala.util.Random
import scala.util.control.NonFatal

/**
  * Jittered exponential backoff for S3, Glue, and other AWS control-plane throttling.
  * Caps total sleep to avoid unbounded job hangs under sustained 503/429 storms.
  */
object ThrottledAwsRetry {
  final case class Settings(
      maxAttempts: Int,
      baseBackoffMs: Long,
      maxBackoffMs: Long,
      capTotalWaitMs: Long
  )

  def fromConfig(
      c: Config
  ): Settings =
    Settings(
      maxAttempts = c.getInt("max-attempts"),
      baseBackoffMs = c.getLong("base-backoff-ms"),
      maxBackoffMs = c.getLong("max-backoff-ms"),
      capTotalWaitMs = c.getLong("cap-total-wait-ms")
    )

  private val rnd: Random = new Random()

  def backoffMillis(
      attempt: Int,
      settings: Settings
  ): Long = {
    val exp = math
      .min(
        settings.maxBackoffMs,
        (settings.baseBackoffMs * math.pow(2, math.max(0, attempt - 1).toDouble)).toLong
      )
    val jitter = if (exp <= 1L) 0L
    else
      rnd.nextInt(math.min(Int.MaxValue - 1, exp.toInt).max(1)) % exp
    math.max(0L, math.min(exp, exp - jitter + (jitter / 2)))
  }

  def shouldAbortStorm(
      attemptsSoFar: Int,
      settings: Settings,
      totalWaitMs: Long
  ): Boolean =
    attemptsSoFar > settings.maxAttempts || totalWaitMs > settings.capTotalWaitMs

  def sleepSafe(
      ms: Long
  ): Unit = {
    if (ms <= 0L) return
    try Thread.sleep(ms)
    catch { case _: InterruptedException => Thread.currentThread().interrupt() }
  }
}
