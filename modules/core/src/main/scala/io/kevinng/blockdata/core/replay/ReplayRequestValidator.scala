package io.kevinng.blockdata.core.replay

import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit

import io.kevinng.blockdata.core.domain.ChainRegistry
import io.kevinng.blockdata.core.manifest.DatasetManifest

/**
  * Validates a targeted replay before scheduling work: the chain must be
  * registered, the window must be bounded and sane, and the dataset must be
  * listed in the manifest for the chosen layer.
  */
object ReplayRequestValidator {
  final case class ReplayRequest(
      chain: String,
      startDs: String,
      endDs: String,
      datasetFamily: String
  )

  sealed abstract class ValidationFailure(val code: String, val detail: String) {
    def asLeft: Left[ValidationFailure, Unit] = Left[ValidationFailure, Unit](this)
  }
  case class UnknownChain(c: String) extends ValidationFailure("E_CHAIN", s"unregistered: $c")
  case class BadDate(e: String) extends ValidationFailure("E_DATE", e)
  case class InvertedWindow(s: String, e: String) extends ValidationFailure("E_RANGE", s"start $s after end $e")
  case class WindowTooWide(days: Long) extends ValidationFailure("E_WIDE", s"exceeds max: $days days")
  case class DatasetNotSupported(family: String, layer: String) extends ValidationFailure("E_DATASET", s"$family for $layer not enabled")

  private val MaxWindowDays: Long = 14L

  def parseDay(
      s: String
  ): Either[ValidationFailure, LocalDate] = {
    if (s == null || s.trim.isEmpty) return BadDate("empty day").asLeft
    val t = s.trim
    if (t.length < 10) return BadDate(s"not YYYY-MM-DD: $s").asLeft
    val head = t.substring(0, 10)
    try Right(LocalDate.parse(head))
    catch { case e: DateTimeParseException => BadDate(e.getMessage).asLeft }
  }

  def assertChainRegistered(
      chain: String
  ): Either[ValidationFailure, Unit] = {
    if (chain == null || chain.trim.isEmpty) return BadDate("empty chain").asLeft
    try {
      val _ = ChainRegistry.get(chain.trim)
      Right(())
    } catch {
      case _: IllegalArgumentException => UnknownChain(chain).asLeft
    }
  }

  def assertWindow(
      startDs: String,
      endDs: String
  ): Either[ValidationFailure, (LocalDate, LocalDate)] = {
    for {
      a <- parseDay(startDs)
      b <- parseDay(endDs)
      r <-
        if (a.isAfter(b)) InvertedWindow(a.toString, b.toString).asLeft
        else
          {
            val span = ChronoUnit.DAYS.between(a, b) + 1L
            if (span > MaxWindowDays) WindowTooWide(span).asLeft
            else Right((a, b))
          }
    } yield r
  }

  def assertDatasetInManifest(
      family: String,
      manifest: DatasetManifest
  ): Either[ValidationFailure, Unit] = {
    if (family == null || family.trim.isEmpty) return BadDate("empty family").asLeft
    if (family == manifest.name || family.contains(manifest.name) || manifest.name.contains(family))
      Right(())
    else
      DatasetNotSupported(
        family,
        manifest.layer
      ).asLeft
  }

  def assertChainAllowedForManifest(
      chain: String,
      manifest: DatasetManifest
  ): Either[ValidationFailure, Unit] = {
    if (manifest.chains.exists(_.equalsIgnoreCase(chain))) Right(())
    else UnknownChain(s"$chain not listed for ${manifest.name}").asLeft
  }

  def validate(
      chain: String,
      startDs: String,
      endDs: String,
      datasetFamily: String,
      manifest: DatasetManifest
  ): Either[ValidationFailure, Unit] = for {
    _ <- assertChainRegistered(chain)
    _ <- assertWindow(startDs, endDs)
    _ <- assertDatasetInManifest(datasetFamily, manifest)
    _ <- assertChainAllowedForManifest(chain, manifest)
  } yield ()
}
