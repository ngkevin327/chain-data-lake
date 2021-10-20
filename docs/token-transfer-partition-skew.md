# Token transfer partition skew report

`TokenTransferPartitionSkewReportJob` aggregates a lightweight per-partition
profile of synthetic row proxies and a simple **skew index** (relative
distance from the mean daily row proxy). On production paths it targets **heavy**
ERC-20 / native transfer families where a single `ds` can accumulate far more
parquet files than the chain average.

## When to run

* After unusual traffic spikes (DEX launches, airdrops) on `ethereum` or `bsc`
  token transfer silver outputs.
* Before a targeted compaction: partitions with a high skew index should be
  coalesced or re-shuffled.

## Out of scope

* The job does not read full transfer tables in CI; the Spark build uses
  `range` fixtures. In production, wire the input to real silver paths and raise
  `shuffle-partitions` for wide windows.
* The companion SQL in `athena/token_transfer_skew_probe.sql` is a placeholder
  for Glue/Athena operations who prefer engine-side heuristics.

## Reading the output

* `skew_index` is relative; compare across `ds` within a single `chain` run, not
  across chains, because `transferVolatility` toggles the synthetic base volume.
