package io.kevinng.blockdata.spark.bronze

object BronzeNormalizationSpec {
  def main(args: Array[String]): Unit = {
    assert(BronzeNormalization.normalizeNullableString(Some("value")) == "value")
    assert(BronzeNormalization.normalizeNullableString(None) == "null")
  }
}
