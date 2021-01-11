package io.kevinng.blockdata.spark.jobs

final case class JobArgs(
  chain: String,
  dataset: String,
  startDate: Option[String],
  endDate: Option[String]
)

object JobArgs {
  def parse(args: Array[String]): JobArgs = {
    val pairs = args.toList
      .sliding(2, 2)
      .collect {
        case List(key, value) if key.startsWith("--") => key.drop(2) -> value
      }
      .toMap

    JobArgs(
      chain = pairs.getOrElse("chain", "ethereum"),
      dataset = pairs.getOrElse("dataset", "transactions"),
      startDate = pairs.get("start-date"),
      endDate = pairs.get("end-date")
    )
  }
}
