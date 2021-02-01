package io.kevinng.blockdata.core.config

object AppConfigSpec {
  def main(args: Array[String]): Unit = {
    val config = AppConfig.load()
    assert(config.appName.nonEmpty)
    assert(config.aws.region.nonEmpty)
    assert(config.kafka.bootstrapServers.nonEmpty)
  }
}
