package io.kevinng.blockdata.spark.transform

object SilverTransformSupport {
  def transactionColumns: List[String] =
    List(
      SchemaCastHelpers.stringColumn("tx_hash"),
      SchemaCastHelpers.stringColumn("from_address"),
      SchemaCastHelpers.stringColumn("to_address"),
        SchemaCastHelpers.decimalColumn("value", 38, 0)
    )

  def tokenTransferColumns: List[String] =
    List(
      SchemaCastHelpers.stringColumn("token_address"),
      SchemaCastHelpers.stringColumn("from_address"),
      SchemaCastHelpers.stringColumn("to_address"),
      SchemaCastHelpers.decimalColumn("value", 38, 0)
    )
}
