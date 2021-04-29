package io.kevinng.blockdata.spark.schema

final case class TokenTransferSchemaDescriptor(
  fields: List[BronzeField]
)

object TokenTransferSchemaDescriptor {
  val default: TokenTransferSchemaDescriptor =
    TokenTransferSchemaDescriptor(
      List(
        BronzeField("token_address", "string", nullable = false),
        BronzeField("from_address", "string", nullable = false),
        BronzeField("to_address", "string", nullable = false),
        BronzeField("value", "string", nullable = false)
      )
    )
}
