package io.kevinng.blockdata.core.manifest

sealed trait DatasetLayer {
  def value: String
}

object DatasetLayer {
  case object Raw extends DatasetLayer {
    override val value: String = "raw"
  }

  case object Bronze extends DatasetLayer {
    override val value: String = "bronze"
  }

  case object Silver extends DatasetLayer {
    override val value: String = "silver"
  }

  case object Gold extends DatasetLayer {
    override val value: String = "gold"
  }
}
