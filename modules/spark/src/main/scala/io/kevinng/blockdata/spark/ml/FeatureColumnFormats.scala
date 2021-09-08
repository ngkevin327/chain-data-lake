package io.kevinng.blockdata.spark.ml

import org.apache.spark.sql.types.{DataType, DecimalType}

object FeatureColumnFormats {
  val TrainingDecimal: DecimalType = new DecimalType(38, 18)

  def forNumericFeatures(
      preferScale18: Boolean
  ): DataType =
    if (preferScale18) new DecimalType(38, 18) else new DecimalType(38, 0)
}
