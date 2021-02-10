package io.kevinng.blockdata.ingestion.kafka

import io.kevinng.blockdata.core.config.KafkaConfig

final case class KafkaClientSettings(
  bootstrapServers: String,
  groupId: String,
  clientId: String,
  pollTimeoutMs: Int,
  lingerMs: Int,
  compressionType: String
)

object KafkaClientSettings {
  def fromConfig(config: KafkaConfig): KafkaClientSettings =
    KafkaClientSettings(
      bootstrapServers = config.bootstrapServers,
      groupId = config.groupId,
      clientId = config.clientId,
      pollTimeoutMs = config.pollTimeoutMs,
      lingerMs = 50,
      compressionType = "snappy"
    )
}
