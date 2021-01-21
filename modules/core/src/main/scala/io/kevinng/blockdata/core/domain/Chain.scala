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

  def fromSlug(value: String): Chain =
    value.trim.toLowerCase match {
      case Ethereum.slug => Ethereum
      case other         => throw new IllegalArgumentException(s"Unsupported chain: $other")
    }
}
