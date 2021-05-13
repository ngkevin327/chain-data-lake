package io.kevinng.blockdata.core.logging

final case class RunContext(
  jobName: String,
  chain: String,
  dataset: String,
  startDate: Option[String],
  endDate: Option[String],
  partitionFilter: Option[String] = None,
  datasetFilter: Option[String] = None
)

object RunContext {
  def dateWindow(startDate: Option[String], endDate: Option[String]): String =
    (startDate, endDate) match {
      case (Some(start), Some(end)) => s"$start:$end"
      case (Some(start), None)      => s"$start:"
      case (None, Some(end))        => s":$end"
      case _                        => "unspecified"
    }
}
