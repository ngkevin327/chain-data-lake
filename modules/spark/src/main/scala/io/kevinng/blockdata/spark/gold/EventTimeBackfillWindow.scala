package io.kevinng.blockdata.spark.gold

import io.kevinng.blockdata.spark.jobs.JobArgs
import org.apache.spark.sql.SparkSession

import java.time.{LocalDate, ZoneId}

/**
  * Resolves a backfill window in chain event time, not in driver clock time, so
  * gold and feature runs align with the timestamps embedded in bronze/silver records.
  */
object EventTimeBackfillWindow {
  val DefaultZone: ZoneId = ZoneId.of("UTC")

  final case class Resolved(
      eventStart: LocalDate,
      eventEndInclusive: LocalDate,
      asOfEventDay: String
  )

  /**
    * Picks the inclusive event-time date range. [[JobArgs]] dates are always interpreted as
    * the chain's logical calendar day in the configured zone, never as "today" in the job runner.
    */
  def fromJobArgs(
      args: JobArgs,
      eventZone: ZoneId = DefaultZone
  ): Resolved = {
    val endFromArgs = args.endDate.orElse(args.startDate)
    val start = parseDay(args.startDate, eventZone)
    val end = parseDay(endFromArgs, eventZone)
    if (end.isBefore(start)
      && args.endDate.isDefined) {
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
    val _ = (spark, chain) // place-holder when reading real silver paths in production
    resolved.asOfEventDay
  }

  private def parseDay(opt: Option[String], _zone: ZoneId): LocalDate =
    opt
      .map(s => LocalDate.parse(s))
      .getOrElse(LocalDate.parse("1970-01-01"))

  /** Lower bound for open-ended backfill when the operator omits an explicit start date. */
  val UnboundedEventStart: LocalDate = LocalDate.parse("1970-01-01")
}
