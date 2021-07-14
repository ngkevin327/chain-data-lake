package io.kevinng.blockdata.core.replay

import io.kevinng.blockdata.core.manifest.DatasetManifest

object ReplayRequestValidatorSpec {
  def main(args: Array[String]): Unit = {
    val m = DatasetManifest(
      "transactions",
      "d",
      "silver",
      1,
      "1.0.0",
      List("ethereum"),
      List("ds"),
      "t",
      generateGoldDdl = true
    )
    val ok = ReplayRequestValidator.validate("ethereum", "2021-07-01", "2021-07-02", "transactions", m)
    assert(ok.isRight)
    val bad = ReplayRequestValidator.validate("unknown", "2021-07-01", "2021-07-02", "transactions", m)
    assert(bad.isLeft)
    val wide = ReplayRequestValidator.assertWindow("2021-01-01", "2021-12-31")
    assert(wide.isLeft)
  }
}
