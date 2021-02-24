package io.kevinng.blockdata.ingestion.kafka

final case class IngestionTopics(
  blockTopic: String,
  transactionTopic: String
)

object IngestionTopics {
  def ethereum: IngestionTopics =
    IngestionTopics(
      blockTopic = TopicNameBuilder.raw("ethereum", "blocks"),
      transactionTopic = TopicNameBuilder.raw("ethereum", "transactions")
    )

  val ethereumBlockTopic: String = ethereum.blockTopic
  val ethereumTransactionTopic: String = ethereum.transactionTopic
}
