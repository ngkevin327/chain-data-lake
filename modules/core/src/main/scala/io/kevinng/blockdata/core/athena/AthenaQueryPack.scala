package io.kevinng.blockdata.core.athena

import scala.io.Source

/**
  * Bundles pre-approved Athena questions used after gold refreshes so oncall can
  * run consistent validation without ad hoc SQL in tickets.
  */
object AthenaQueryPack {
  def loadGoldSanity(): String = {
    val is = Option(getClass.getClassLoader.getResourceAsStream("athena/gold_sanity.sql"))
      .getOrElse(throw new IllegalStateException("missing athena/gold_sanity.sql"))
    val s = Source.fromInputStream(is, "UTF-8")
    try s.mkString
    finally s.close()
  }

  def statements(raw: String): List[String] =
    raw
      .split(";\n")
      .toList
      .map(_.trim)
      .filter(s => s.nonEmpty && !s.startsWith("--"))

  def forDatabase(fromTemplate: String, database: String): String =
    fromTemplate.replace("blockdata_local", database)
}
