package io.kevinng.blockdata.spark.bronze

object BronzeNormalization {
  def normalizeNullableString(value: Option[String]): String =
    value match {
      case Some(existing) => existing
      case None           => "null"
    }
}
