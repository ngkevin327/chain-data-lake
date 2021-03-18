package io.kevinng.blockdata.spark.transform

object SchemaCastHelpers {
  def stringColumn(column: String): String = s"cast($column as string)"

  def longColumn(column: String): String = s"cast($column as bigint)"

  def decimalColumn(column: String, precision: Int, scale: Int): String =
    s"cast($column as decimal($precision,$scale))"
}
