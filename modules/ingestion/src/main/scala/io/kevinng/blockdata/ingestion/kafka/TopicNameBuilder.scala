package io.kevinng.blockdata.ingestion.kafka

object TopicNameBuilder {
  def raw(chain: String, dataset: String): String =
    s"raw.$chain.$dataset"
}
