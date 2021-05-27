package io.kevinng.blockdata.core.gold

import java.time.Instant

/**
  * Glue/Athena `tblproperties` keys for surfacing data freshness in catalog exports and ops
  * dashboards without scanning underlying prefixes.
  */
object GoldTableFreshness {
  val DataFreshnessKey: String = "data_freshness_ds"
  val PublishedAtKey: String = "published_at_utc"
  val LayerKey: String = "dataset_layer"
  val LayerValueGold: String = "gold"

  def forPartition(
      asOfEventDay: String
  ): Map[String, String] = Map(
    DataFreshnessKey -> asOfEventDay,
    PublishedAtKey -> Instant.now().toString, // when Glue registration was emitted
    LayerKey -> LayerValueGold
  )
}
