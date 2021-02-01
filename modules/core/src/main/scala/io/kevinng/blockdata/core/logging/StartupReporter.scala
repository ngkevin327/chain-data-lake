package io.kevinng.blockdata.core.logging

import io.kevinng.blockdata.core.config.AppConfig

object StartupReporter {
  def emit(config: AppConfig, component: String): Unit = {
    val context = RunContext(component, "system", "startup", None, None)
    JobLogger.info(context, s"app=${config.appName} env=${config.environment.name}")
    JobLogger.info(context, s"awsRegion=${config.aws.region} rawBucket=${config.aws.rawBucket}")
    JobLogger.info(context, s"kafkaBootstrap=${config.kafka.bootstrapServers}")
  }
}
