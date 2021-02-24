package io.kevinng.blockdata.core.aws

import io.kevinng.blockdata.core.config.StorageConfig

final case class S3PathLocator(storage: StorageConfig, settings: AwsSettings) {
  def rawRoot: String = s"s3://${settings.rawBucket}/${storage.rawPrefix}"

  def curatedRoot: String = s"s3://${settings.curatedBucket}"

  def bronzeRoot: String = s"$curatedRoot/${storage.bronzePrefix}"

  def silverRoot: String = s"$curatedRoot/${storage.silverPrefix}"

  def goldRoot: String = s"$curatedRoot/${storage.goldPrefix}"

  def checkpointRoot: String = s"s3://${settings.rawBucket}/${storage.checkpointPrefix}"

  def replayRoot: String = s"s3://${settings.rawBucket}/${storage.replayPrefix}"

  def deadLetterRoot: String = s"s3://${settings.rawBucket}/${storage.deadLetterPrefix}"
}
