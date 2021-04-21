package io.kevinng.blockdata.ingestion.parser

object SimpleJsonFieldExtractor {
  def stringValue(raw: String, field: String): String = {
    val token = "\"" + field + "\""
    val start = raw.indexOf(token)
    if (start < 0) {
      ""
    } else {
      val colon = raw.indexOf(':', start)
      val valueStart = raw.indexOf('"', colon + 1)
      val valueEnd = raw.indexOf('"', valueStart + 1)
      if (valueStart < 0 || valueEnd < 0) "" else raw.substring(valueStart + 1, valueEnd)
    }
  }

  def normalizeHex(value: String): String = {
    val trimmed = Option(value).getOrElse("").trim.toLowerCase
    if (trimmed.isEmpty) ""
    else if (trimmed.startsWith("0x")) trimmed else s"0x$trimmed"
  }

  def numberValue(raw: String, field: String): String = {
    val token = "\"" + field + "\""
    val start = raw.indexOf(token)
    if (start < 0) {
      ""
    } else {
      val colon = raw.indexOf(':', start)
      val remainder = raw.substring(colon + 1).dropWhile(ch => ch == ' ' || ch == '"')
      remainder.takeWhile(ch => ch.isDigit)
    }
  }
}
