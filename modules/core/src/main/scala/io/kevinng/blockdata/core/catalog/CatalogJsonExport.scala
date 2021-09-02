package io.kevinng.blockdata.core.catalog

import io.kevinng.blockdata.core.manifest.DatasetManifest

import java.time.Instant
import java.time.format.DateTimeFormatter

/**
  * Produces one JSON line per dataset for the external catalog and discovery
  * automation jobs. 2021-09 adds freshness SLOs and a normalized owner string.
  */
object CatalogJsonExport {
  def renderLine(
      manifest: DatasetManifest,
      freshnessSloHours: Int,
      ownerDisplay: String
  ): String = {
    val t = DateTimeFormatter.ISO_INSTANT.format(Instant.now())
    val aud = manifest.audienceTags.map(a => s""""${escape(a)}"""").mkString(",")
    val ch = manifest.chains.map(c => s""""${escape(c)}"""").mkString(",")
    val pt = manifest.partitions.map(p => s""""${escape(p)}"""").mkString(",")
    s"""{"name":"${escape(manifest.name)}","export_time":"$t","description":"${escape(manifest.description)}","layer":"${escape(manifest.layer)}","schema_version":"${escape(
      manifest.schemaVersion
    )}","chains":[$ch],"partitions":[$pt],"owner":"${escape(
      ownerDisplay
    )}","manifest_owner_raw":"${escape(
      manifest.owner
    )}","expected_freshness_slo_hours":$freshnessSloHours,"audience_tags":[$aud],"generate_gold_ddl":${manifest.generateGoldDdl}}"""
  }

  def expectedFreshnessSlo(
      defaultHours: Int,
      layer: String
  ): Int =
    if (layer == "gold" || layer == "silver") math.max(defaultHours, 4) else defaultHours

  def ownerDisplayName(
      raw: String
  ): String =
    raw
      .replace("data-platform", "Data Platform")
      .replace("data-science", "Data Science")
      .replace("-", " ")

  private def escape(
      s: String
  ): String =
    s.replace("\\", "\\\\").replace("\"", "\\\"")
}
