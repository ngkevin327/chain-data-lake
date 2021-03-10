package io.kevinng.blockdata.spark.schema

final case class BronzeSchemaDescriptor(
  dataset: String,
  fields: List[BronzeField]
)

object BronzeSchemaDescriptor {
  val transactions: BronzeSchemaDescriptor =
    BronzeSchemaDescriptor(
      dataset = "transactions",
      fields = List(
        BronzeField("chain", "string", nullable = false),
        BronzeField("event_id", "string", nullable = false),
        BronzeField("event_timestamp", "string", nullable = false),
        BronzeField("payload", "string", nullable = false)
      )
    )
}
