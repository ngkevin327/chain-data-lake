package io.kevinng.blockdata.core.export

import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.aws.AwsSettings

/**
  * Compares an export prefix under S3 with the partitions Glue/Athena would list
  * for the same table id; logs a one-line result for the CI validator.
  */
object ExportReconciliation {
  def describeCheck(
      exportPrefix: String,
      athenaTable: String
  ): String =
    s"reconciler export=$exportPrefix athenaTable=$athenaTable status=pending-implementation"

  def withConfig(
      c: AppConfig
  ): String = {
    val a = AwsSettings.fromConfig(c)
    s"reconciler account=${a.region} (bucket elided in logs)"
  }
}
