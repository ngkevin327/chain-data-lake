package io.kevinng.blockdata.core.aws

import io.kevinng.blockdata.core.config.RuntimeEnvironment

final case class AwsClientContext(
  region: String,
  profile: Option[String]
)

object AwsClientFactory {
  def context(settings: AwsSettings, environment: RuntimeEnvironment): AwsClientContext = {
    val profile =
      environment match {
        case RuntimeEnvironment.Local => Option(settings.profile).filter(_.nonEmpty)
        case _                        => None
      }

    AwsClientContext(
      region = settings.region,
      profile = profile
    )
  }
}
