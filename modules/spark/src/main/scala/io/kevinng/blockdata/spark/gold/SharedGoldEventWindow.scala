package io.kevinng.blockdata.spark.gold

import io.kevinng.blockdata.spark.jobs.JobArgs
import org.apache.spark.sql.SparkSession

import java.time.{LocalDate, ZoneId}

/**
  * Shared window resolution for all gold-layer jobs. Centralizes the rule that
  * CLI dates describe chain event time; driver clock and Spark processing time
  * are never used as primary partition keys for curated outputs.
  */
object SharedGoldEventWindow {
  val DefaultZone: ZoneId = ZoneId.of("UTC")

  final case class Resolved(
      eventStart: LocalDate,
      eventEndInclusive: LocalDate,
      asOfEventDay: String
  )

  def fromJobArgs(
      args: JobArgs,
      eventZone: ZoneId = DefaultZone
  ): Resolved = {
    val endFromArgs = args.endDate.orElse(args.startDate)
    val start = parseDay(args.startDate, eventZone)
    val end = parseDay(endFromArgs, eventZone)
    if (end.isBefore(start) && args.endDate.isDefined) {
      throw new IllegalArgumentException(
        "end-date is before start-date in event time; check chain backfill range"
      )
    }
    val endInclusive = if (end.isBefore(start)) start else end
    Resolved(
      eventStart = start,
      eventEndInclusive = endInclusive,
      asOfEventDay = endInclusive.toString
    )
  }

  def describe(resolved: Resolved, chain: String): String =
    s"chain=$chain event_start=${resolved.eventStart} event_end_inclusive=${resolved.eventEndInclusive} (event time, not job time)"

  def latestEventDayInFrame(spark: SparkSession, chain: String, resolved: Resolved): String = {
    val _ = (spark, chain) // when wired to silver reads, narrow using max(event_ts) per day
    resolved.asOfEventDay
  }

  private def parseDay(opt: Option[String], _zone: ZoneId): LocalDate =
    opt.map(s => LocalDate.parse(s)).getOrElse(LocalDate.parse("1970-01-01"))
}
