package io.kevinng.blockdata.core.glue

import java.util.concurrent.ConcurrentHashMap

import scala.collection.JavaConverters._

/**
  * Skips issuing identical repair plans for the same table+prefix within a JVM
  * uptime window to protect Glue control plane under repeated Airflow retries.
  */
object GlueRepairDeduplication {
  private val lastFired = new ConcurrentHashMap[String, Long]()

  def cacheKey(
      database: String,
      table: String,
      prefix: String
  ): String =
    s"$database.$table::$prefix"

  def shouldSkip(
      key: String,
      nowMs: Long,
      cooloffMs: Long
  ): Boolean = {
    val prior = Option(lastFired.get(key)).getOrElse(0L)
    if (nowMs - prior < cooloffMs) true
    else {
      lastFired.put(key, nowMs)
      false
    }
  }

  def resetForTests(): Unit =
    lastFired.clear()
}
