package io.kevinng.blockdata.core.backfill

import java.time.{Duration, LocalDate}
import java.time.temporal.ChronoUnit
import scala.collection.immutable

/**
  * Splits large historical ranges into day-bounded spark submissions so operators
  * can reprocess curated datasets without a single unbounded job.
  */
object IncrementalBackfillRunner {
  def plan(
      request: BackfillRequest
  ): List[BackfillChunk] = {
    val n = math.max(1, request.maxPartitionsPerRun)
    val days: Iterator[LocalDate] =
      Iterator
        .iterate(request.fromInclusive)(d => d.plusDays(1))
        .takeWhile(d => !d.isAfter(request.toInclusive))
    val groups = days.grouped(n).toList
    if (groups.isEmpty) {
      return Nil
    }
    val total = groups.length
    groups.zipWithIndex.map { case (group, i) =>
      BackfillChunk(
        request,
        group.head,
        group.last,
        i + 1,
        total
      )
    }
  }

  def estimatedDuration(slices: List[BackfillChunk], minutesPerDay: Int = 5): Duration = {
    if (slices.isEmpty) Duration.ZERO
    else {
      val maxDays = slices.map { c =>
        ChronoUnit.DAYS.between(c.sliceFrom, c.sliceToInclusive) + 1
      }.max
      val totalMinutes = (maxDays * minutesPerDay * slices.length).toLong
      Duration.ofMinutes(math.max(1, totalMinutes))
    }
  }

  def ordered(
      chunks: List[BackfillChunk]
  ): immutable.Seq[BackfillChunk] =
    chunks.sortBy(c => c.sliceFrom)
}
