package io.kevinng.blockdata.spark.jobs

final case class JobArgs(
  chain: String,
  dataset: String,
  startDate: Option[String],
  endDate: Option[String],
  partitionFilter: Option[String],
  datasetFilter: Option[String]
)

object JobArgs {
  def parse(args: Array[String]): JobArgs = {
    require(args.length % 2 == 0, "Expected key/value pairs for job arguments")
    val pairs = args.toList
      .sliding(2, 2)
      .collect {
        case List(key, value) if key.startsWith("--") => key.drop(2) -> value
      }
      .toMap

    val parsed = JobArgs(
      chain = pairs.getOrElse("chain", "ethereum"),
      dataset = pairs.getOrElse("dataset", "transactions"),
      startDate = pairs.get("start-date"),
      endDate = pairs.get("end-date"),
      partitionFilter = pairs.get("partition-filter"),
      datasetFilter = pairs.get("dataset-filter")
    )

    validate(parsed)
    parsed
  }

  private def validate(args: JobArgs): Unit = {
    require(args.chain.nonEmpty, "Missing required argument --chain")
    require(args.dataset.nonEmpty, "Missing required argument --dataset")
    require(args.startDate.forall(_.nonEmpty), "Empty start-date is not allowed")
    require(args.endDate.forall(_.nonEmpty), "Empty end-date is not allowed")
    require(args.partitionFilter.forall(_.nonEmpty), "Empty partition-filter is not allowed")
    require(args.datasetFilter.forall(_.nonEmpty), "Empty dataset-filter is not allowed")
  }
}
