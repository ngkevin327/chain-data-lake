package io.kevinng.blockdata.core.domain

sealed trait Chain {
  def slug: String
  def chainId: Long
  def nativeSymbol: String
}

object Chain {
  case object Ethereum extends Chain {
    override val slug: String = "ethereum"
    override val chainId: Long = 1L
    override val nativeSymbol: String = "ETH"
  }

  case object Polygon extends Chain {
    override val slug: String = "polygon"
    override val chainId: Long = 137L
    override val nativeSymbol: String = "MATIC"
  }

  case object Bsc extends Chain {
    override val slug: String = "bsc"
    override val chainId: Long = 56L
    override val nativeSymbol: String = "BNB"
  }

  def fromSlug(value: String): Chain =
    value.trim.toLowerCase match {
      case Ethereum.slug => Ethereum
      case Polygon.slug  => Polygon
      case Bsc.slug      => Bsc
      case other         => throw new IllegalArgumentException(s"Unsupported chain: $other")
    }
}
