package io.kevinng.blockdata.core.aws

import io.kevinng.blockdata.core.config.{AppConfig, RuntimeEnvironment}

final case class ResolvedAwsRuntime(
  clientContext: AwsClientContext,
  usePathStyleAccess: Boolean
)

object LocalAwsResolver {
  def resolve(config: AppConfig): ResolvedAwsRuntime = {
    val settings = AwsSettings.fromConfig(config)
    val clientContext = AwsClientFactory.context(settings, config.environment)
    val usePathStyleAccess = config.environment == RuntimeEnvironment.Local

    ResolvedAwsRuntime(
      clientContext = clientContext,
      usePathStyleAccess = usePathStyleAccess
    )
  }
}
