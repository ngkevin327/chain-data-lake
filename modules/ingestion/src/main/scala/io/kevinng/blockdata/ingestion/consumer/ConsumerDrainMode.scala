package io.kevinng.blockdata.ingestion.consumer

import io.kevinng.blockdata.core.logging.{JobLogger, RunContext}

/**
  * Controlled drain: finish the current in-memory batch, flush to S3, then stop
  * polling Kafka to allow safe deploys without losing in-flight work.
  */
object ConsumerDrainMode {
  @volatile private var drainRequested: Boolean = false
  @volatile private var lastReason: Option[String] = None

  def requestDrain(
      reason: String
  ): Unit = {
    drainRequested = true
    lastReason = Some(reason)
  }

  def isDrainRequested: Boolean = drainRequested

  def lastDrainReason: Option[String] = lastReason

  /** Returns `false` when a deploy wants the consumer to finish its batch and stop. */
  def canStartNewPoll: Boolean = !drainRequested

  def logState(
      ctx: RunContext
  ): Unit = {
    val r = lastReason.getOrElse("n/a")
    JobLogger.info(ctx, s"consumerDrainMode active=$drainRequested reason=$r")
  }

  def resetForTests(): Unit = {
    drainRequested = false
    lastReason = None
  }
}
