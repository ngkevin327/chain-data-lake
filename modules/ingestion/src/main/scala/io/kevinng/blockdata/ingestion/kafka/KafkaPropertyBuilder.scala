package io.kevinng.blockdata.ingestion.kafka

import java.util.Properties

object KafkaPropertyBuilder {
  def consumerProperties(settings: KafkaClientSettings): Properties = {
    val properties = new Properties()
    properties.put("bootstrap.servers", settings.bootstrapServers)
    properties.put("group.id", settings.groupId)
    properties.put("client.id", settings.clientId)
    properties.put("enable.auto.commit", "false")
    properties.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer")
    properties.put("value.deserializer", "org.apache.kafka.common.serialization.StringDeserializer")
    properties
  }

  def producerProperties(settings: KafkaClientSettings): Properties = {
    val properties = new Properties()
    properties.put("bootstrap.servers", settings.bootstrapServers)
    properties.put("client.id", settings.clientId)
    properties.put("compression.type", settings.compressionType)
    properties.put("linger.ms", settings.lingerMs.toString)
    properties.put("acks", "all")
    properties
  }
}
