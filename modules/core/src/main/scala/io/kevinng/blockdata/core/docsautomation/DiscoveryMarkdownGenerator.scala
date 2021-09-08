package io.kevinng.blockdata.core.docsautomation

import io.kevinng.blockdata.core.manifest.{DatasetManifest, ManifestCatalog}

/**
  * Renders a human-oriented markdown page per dataset for static discovery.
  * Template file lives under `docs/catalog-generation/templates` after the docs
  * tooling refactor; before that, an inline default is used.
  */
object DiscoveryMarkdownGenerator {
  def page(
      m: DatasetManifest,
      qualityFlags: Map[String, String] = Map.empty,
      usageNote: String = ""
  ): String = {
    val aud = m.audienceTags.mkString(", ")
    val q = qualityFlags.map { case (k, v) => s"- $k: $v" }.mkString("\n")
    val u = if (usageNote.isEmpty) "_TBD by owner_" else usageNote
    s"""# ${m.name}
       |
       |${m.description}
       |
       |* **layer:** ${m.layer}
       |* **schema version:** ${m.schemaVersion}
       |* **chains:** ${m.chains.mkString(", ")}
       |* **partitions:** ${m.partitions.mkString(", ")}
       |* **owner:** ${m.owner}
       |* **audience tags:** $aud
       |* **readiness:** ${readiness(m)}
       |
       |## Data quality flags
       |
       |$q
       |
       |## Usage
       |
       |$u
       |""".stripMargin
  }

  def renderCatalog(): String =
    ManifestCatalog
      .loadAll()
      .map(page(_))
      .mkString("\n---\n\n")

  def readiness(
      m: DatasetManifest
  ): String =
    if (m.layer == "gold") "GA" else "maturing"
}
