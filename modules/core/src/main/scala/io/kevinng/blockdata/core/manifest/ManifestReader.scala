package io.kevinng.blockdata.core.manifest

import com.typesafe.config.ConfigFactory
import scala.io.Source

object ManifestReader {
  def load(datasetName: String): DatasetManifest = {
    val path = s"datasets/$datasetName.conf"
    val resource = Option(getClass.getClassLoader.getResource(path))
      .getOrElse(throw new IllegalArgumentException(s"Unknown dataset manifest: $datasetName"))

    val source = Source.fromURL(resource)
    try parse(source.mkString)
    finally source.close()
  }

  def parse(raw: String): DatasetManifest = {
    val config = ConfigFactory.parseString(raw).getConfig("dataset")
    val ver = config.getInt("version")
    DatasetManifest(
      name = config.getString("name"),
      description = config.getString("description"),
      layer = config.getString("layer"),
      version = ver,
      schemaVersion =
        if (config.hasPath("schema-version")) config.getString("schema-version")
        else s"v$ver.0.0",
      chains = config.getStringList("chains").toArray.toList.map(_.toString),
      partitions = config.getStringList("partitions").toArray.toList.map(_.toString),
      owner = if (config.hasPath("owner") && !config.getString("owner").trim.isEmpty) {
        config.getString("owner")
      } else {
        "data-platform"
      },
      generateGoldDdl = if (config.hasPath("generate-gold-ddl")) config.getBoolean("generate-gold-ddl")
      else true,
      audienceTags = if (config.hasPath("audience-tags")) {
        config.getStringList("audience-tags").toArray.toList.map(_.asInstanceOf[String])
      } else {
        List.empty
      }
    )
  }

  def withChainOverlay(manifest: DatasetManifest, chain: String): (DatasetManifest, ChainManifestOverlay) =
    manifest -> ChainManifestOverlayRegistry.forChain(chain)

  /** For first-time datasets there is no history file yet; returns `Nil` instead of failing. */
  def loadSchemaHistoryLines(datasetName: String): List[String] = {
    val p = s"schema-history/${datasetName}_history.log"
    val res = Option(getClass.getClassLoader.getResource(p))
    res
      .map { url =>
        val s = Source.fromURL(url, "UTF-8")
        try s.getLines().toList
        finally s.close()
      }
      .getOrElse(Nil)
  }
}
