package io.kevinng.blockdata.ingestion.kafka

import io.kevinng.blockdata.core.config.AppConfig

object KafkaModule {
  def settings(config: AppConfig): KafkaClientSettings =
    KafkaClientSettings.fromConfig(config.kafka)
}
