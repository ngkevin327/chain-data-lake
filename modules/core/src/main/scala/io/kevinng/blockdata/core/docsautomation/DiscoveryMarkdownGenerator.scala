package io.kevinng.blockdata.core.docsautomation

import io.kevinng.blockdata.core.manifest.{DatasetManifest, ManifestCatalog}

import scala.io.Source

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
    val merged = if (qualityFlags.isEmpty) defaultDataQuality(m) else qualityFlags
    val q = merged.map { case (k, v) => s"- $k: $v" }.mkString("\n")
    val u = usageText(m, usageNote)
    val rs = readinessScore(m)
    loadCatalogTemplate() match {
      case Some(t) =>
        t.replace("{{name}}", m.name)
          .replace("{{description}}", m.description)
          .replace("{{layer}}", m.layer)
          .replace("{{schemaVersion}}", m.schemaVersion)
          .replace("{{chains}}", m.chains.mkString(", "))
          .replace("{{partitions}}", m.partitions.mkString(", "))
          .replace("{{owner}}", m.owner)
          .replace("{{audience}}", aud)
          .replace("{{readinessLabel}}", readiness(m))
          .replace("{{readinessScore}}", rs.toString)
          .replace("{{dataQuality}}", q)
          .replace("{{usage}}", u)
      case None =>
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
      |* **readiness:** ${readiness(m)} (score ${readinessScore(m)})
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
  }

  def loadCatalogTemplate(): Option[String] = {
    val p = "catalog-generation/dataset.md.tpl"
    val u = Option(getClass.getClassLoader.getResource(p))
    u.map { url =>
      val s = Source.fromURL(url, "UTF-8")
      try s.mkString
      finally s.close()
    }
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

  def defaultDataQuality(
      m: DatasetManifest
  ): Map[String, String] =
    Map(
      "freshness" -> "see max(ds) in monitoring",
      "null_rate" -> "see null-rate report",
      "duplicates" -> "see compaction diagnostics"
    ).++(
      if (m.layer == "gold") Map("layer_policy" -> "stricter SLO")
      else Map.empty
    )

  def usageText(
      m: DatasetManifest,
      usageNote: String
  ): String = {
    val n = if (usageNote.isEmpty) m.description.take(200) else usageNote
    if (n.trim.isEmpty) "_TBD by owner_" else n
  }

  def readinessScore(
      m: DatasetManifest
  ): Int =
    if (m.layer == "gold" && m.audienceTags.contains("analyst")) 80
    else if (m.layer == "gold") 60
    else 40
}
