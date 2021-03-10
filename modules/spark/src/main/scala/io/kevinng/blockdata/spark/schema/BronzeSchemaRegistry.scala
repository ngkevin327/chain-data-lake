package io.kevinng.blockdata.spark.schema

object BronzeSchemaRegistry {
  def forDataset(dataset: String): BronzeSchemaDescriptor =
    dataset match {
      case "transactions" => BronzeSchemaDescriptor.transactions
      case other          => throw new IllegalArgumentException(s"Unknown bronze schema for $other")
    }
}
