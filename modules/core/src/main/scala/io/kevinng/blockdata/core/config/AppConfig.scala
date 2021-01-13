package io.kevinng.blockdata.core.config

import com.typesafe.config.{Config, ConfigFactory}
import scala.collection.JavaConverters._

final case class AwsConfig(
  region: String,
  rawBucket: String,
  curatedBucket: String,
  glueDatabase: String,
  profile: String
)

final case class KafkaConfig(
  bootstrapServers: String,
  groupId: String,
  clientId: String,
  pollTimeoutMs: Int
)

final case class StorageConfig(
  rawPrefix: String,
  bronzePrefix: String,
  silverPrefix: String,
  goldPrefix: String,
  checkpointPrefix: String
)

final case class AppConfig(
  appName: String,
  environment: RuntimeEnvironment,
  aws: AwsConfig,
  kafka: KafkaConfig,
  storage: StorageConfig
)

object AppConfig {
  def load(): AppConfig = {
    val baseConfig = ConfigFactory.load()
    val env = sys.env.getOrElse("PLATFORM_ENV", "local")
    val overrideConfig = ConfigFactory.parseMap(Map("platform.environment" -> env).asJava)
    val merged = overrideConfig.withFallback(baseConfig).resolve()
    fromConfig(merged.getConfig("platform"))
  }

  def fromConfig(config: Config): AppConfig =
    AppConfig(
      appName = config.getString("app-name"),
      environment = RuntimeEnvironment.fromString(config.getString("environment")),
      aws = AwsConfig(
        region = config.getString("aws.region"),
        rawBucket = config.getString("aws.raw-bucket"),
        curatedBucket = config.getString("aws.curated-bucket"),
        glueDatabase = config.getString("aws.glue-database"),
        profile = config.getString("aws.profile")
      ),
      kafka = KafkaConfig(
        bootstrapServers = config.getString("kafka.bootstrap-servers"),
        groupId = config.getString("kafka.group-id"),
        clientId = config.getString("kafka.client-id"),
        pollTimeoutMs = config.getInt("kafka.poll-timeout-ms")
      ),
      storage = StorageConfig(
        rawPrefix = config.getString("storage.raw-prefix"),
        bronzePrefix = config.getString("storage.bronze-prefix"),
        silverPrefix = config.getString("storage.silver-prefix"),
        goldPrefix = config.getString("storage.gold-prefix"),
        checkpointPrefix = config.getString("storage.checkpoint-prefix")
      )
    )

  def isLocal(config: AppConfig): Boolean =
    config.environment == RuntimeEnvironment.Local
}
