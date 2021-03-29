package io.kevinng.blockdata.spark.silver

object ChainIdResolver {
  def resolve(sourceChainId: Option[Long], fallbackChainId: Long): Long =
    sourceChainId.getOrElse(fallbackChainId)
}
