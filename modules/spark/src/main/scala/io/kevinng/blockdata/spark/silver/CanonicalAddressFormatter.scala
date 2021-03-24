package io.kevinng.blockdata.spark.silver

object CanonicalAddressFormatter {
  def normalize(address: String): String =
    Option(address).map(_.trim.toLowerCase).getOrElse("")
}
