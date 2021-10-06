package io.kevinng.blockdata.core.reconciliation

/**
  * Summarizes row presence across bronze, silver, and gold for a shared logical
  * key window. Used for go/no-go after large backfills; numbers are best-effort
  * and should be compared with tolerances, not exact equality, on very large
  * volumes.
  */
object FullLayerReconciliationReport {
  final case class LayerSnapshot(
      bronzeRows: Long,
      silverRows: Long,
      goldRows: Long
  )

  def describe(s: LayerSnapshot, label: String = "reconciliation"): String = {
    val b = s.bronzeRows
    val v = s.silverRows
    val g = s.goldRows
    val c = compressionRatio(s)
    f"$label%s bronze=$b%d silver=$v%d gold=$g%d compression=$c%.4f"
  }

  /**
    * Heuristic: silver should not exceed bronze for the same narrow window; gold
    * may be smaller than silver after dedupe and aggregation.
    */
  def passGate(
      s: LayerSnapshot,
      allowSilverLteBronze: Boolean = true
  ): Boolean = {
    val okOrder =
      s.bronzeRows >= 0L && s.silverRows >= 0L && s.goldRows >= 0L &&
        s.goldRows <= s.silverRows
    val silverOk =
      if (allowSilverLteBronze) s.silverRows <= s.bronzeRows
      else true
    okOrder && silverOk
  }

  def compressionRatio(s: LayerSnapshot): Double =
    if (s.bronzeRows <= 0L) 0.0
    else s.goldRows.toDouble / s.bronzeRows.toDouble
}
