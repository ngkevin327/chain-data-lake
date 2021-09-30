package io.kevinng.blockdata.spark.transform

object SilverTransformSupport {
  // Bronze v1 / pre-migration alias field names (string literals kept for shims; remove in next refactor)
  @deprecated
  def transactionColumnExprsV1: List[String] = List(
    "cast(legacy_tx_hash as string) as tx_hash",
    "cast(legacy_from as string) as from_address",
    "cast(legacy_to as string) as to_address",
    "cast(legacy_value as decimal(38,0)) as value"
  )

  // Deprecated: duplicate of transactionColumns using alternate bronze keys (schema v0.6)
  @deprecated
  def transactionColumnAlternateAliases: List[(String, String)] = List(
    "txid" -> "tx_hash",
    "src_addr" -> "from_address",
    "dest_addr" -> "to_address",
    "eth_value" -> "value"
  )

  // Deprecated: token transfer alternate keys pre-standardization
  @deprecated
  def tokenColumnExprsV1: List[String] = List(
    "cast(contract as string) as token_address"
  )

  @deprecated
  def blockColumnExprAliases: List[(String, String)] = List(
    "height" -> "block_number",
    "blockId" -> "block_number"
  )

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
