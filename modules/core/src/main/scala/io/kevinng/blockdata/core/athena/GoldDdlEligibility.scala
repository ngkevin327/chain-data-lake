package io.kevinng.blockdata.core.athena

import io.kevinng.blockdata.core.manifest.DatasetManifest

object GoldDdlEligibility {
  def mayEmitGoldDdl(
      manifest: DatasetManifest
  ): Boolean = manifest.generateGoldDdl

  def reason(
      manifest: DatasetManifest
  ): String =
    if (manifest.generateGoldDdl) "enabled by manifest"
    else
      s"suppressed: generate-gold-ddl=false for ${manifest.name} (experimental or uncontracted gold)"
}
