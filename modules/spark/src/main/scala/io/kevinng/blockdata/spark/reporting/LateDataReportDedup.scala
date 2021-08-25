package io.kevinng.blockdata.spark.reporting

import java.util.concurrent.ConcurrentHashMap

import scala.collection.JavaConverters._

/**
  * Prevents double-counting the same `chain`+`ds` late-data report when operators
  * re-run the reporting job for overlapping Airflow retries.
  */
object LateDataReportDedup {
  private val seen = new ConcurrentHashMap[String, java.lang.Boolean]()

  def key(
      chain: String,
      ds: String
  ): String =
    s"$chain::$ds"

  def firstTime(
      k: String
  ): Boolean = {
    val prior = seen.putIfAbsent(k, java.lang.Boolean.TRUE)
    prior == null
  }

  def resetForTests(): Unit =
    seen.clear()
}
