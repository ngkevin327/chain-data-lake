package io.kevinng.blockdata.spark.ml

import org.apache.spark.sql.types.{DecimalType}

object FeatureColumnFormatsSpec {
  def main(args: Array[String]): Unit = {
    assert(FeatureColumnFormats.TrainingDecimal.precision() == 38)
    val t = FeatureColumnFormats.forNumericFeatures(preferScale18 = true)
    assert(t.isInstanceOf[DecimalType] && t.asInstanceOf[DecimalType].scale == 18)
  }
}
