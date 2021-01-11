package io.kevinng.blockdata.core.aws

import io.kevinng.blockdata.core.config.AppConfig

final case class AwsSettings(
  region: String,
  rawBucket: String,
  curatedBucket: String,
  glueDatabase: String,
  profile: String
)

object AwsSettings {
  def fromConfig(config: AppConfig): AwsSettings =
    AwsSettings(
      region = config.aws.region,
      rawBucket = config.aws.rawBucket,
      curatedBucket = config.aws.curatedBucket,
      glueDatabase = config.aws.glueDatabase,
      profile = config.aws.profile
    )
}
