package io.kevinng.blockdata.spark.metrics

import io.kevinng.blockdata.core.logging.{JobLogger, RunContext}
import org.apache.spark.sql.SparkSession

/**
  * Collects simple bucketed latency statistics for bronze partition writes. The
  * values are log-line based in this repository snapshot; production can bridge to
  * metrics systems via listeners.
  */
object BronzeWriteLatencyHistogram {
  val Buckets: Vector[Long] = Vector(50, 100, 250, 500, 1000, 2000, 5000, 10000)

  final case class Sample(
      chain: String,
      dataset: String,
      writeMs: Long
  )

  final case class Aggregated(
      chain: String,
      dataset: String,
      count: Int,
      p50BoundMs: Long,
      maxMs: Long,
      histogram: Map[String, Int]
  )

  def bucketLabel(
      writeMs: Long
  ): String = {
    val b = Buckets.find(_ >= writeMs).getOrElse(Buckets.last)
    s"<=$b"
  }

  def aggregate(
      samples: Seq[Sample]
  ): List[Aggregated] = {
    val g = samples.groupBy(s => (s.chain, s.dataset))
    g.map { case ((ch, ds), row) =>
      val ms = row.map(_.writeMs).sorted
      val maxMs = ms.lastOption.getOrElse(0L)
      val p50 = ms.drop((ms.length * 0.5).toInt).headOption.getOrElse(0L)
      val hist = row.groupBy(s => bucketLabel(s.writeMs)).map { case (k, v) => k -> v.size }
      Aggregated(ch, ds, row.length, p50, maxMs, hist)
    }.toList
  }

  def logSummary(
      ctx: RunContext,
      agg: Aggregated
  ): Unit = {
    val h = agg.histogram.toSeq.sortBy(_._1).map { case (b, c) => s"$b=$c" }.mkString(" ")
    JobLogger.info(
      ctx,
      s"bronzeWriteLatency chain=${agg.chain} dataset=${agg.dataset} n=${agg.count} p50<=${agg.p50BoundMs}ms maxMs=${agg.maxMs} $h"
    )
  }

  def runInlineProbe(
      spark: SparkSession,
      ctx: RunContext
  ): Unit = {
    val _ = spark
    val fake = List(
      Sample("ethereum", "blocks", 80L),
      Sample("ethereum", "blocks", 400L),
      Sample("ethereum", "blocks", 1200L)
    )
    aggregate(fake).foreach(logSummary(ctx, _))
  }
}
