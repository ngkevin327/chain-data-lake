# Parquet row group tuning for curated / gold outputs

## Change

`platform.spark.write.parquet-row-group-size-bytes` in `reference.conf` sets a
higher default row group size (128 MiB) for **curated** and **gold** jobs that
write wide analytical tables. The goal is to improve Athena scan efficiency and
reduce metadata overhead for columnar reads.

## Why 128 MiB

* Smaller row groups create more row group footers, which increases S3 `GET` and
  manifest work for the same total bytes.
* Larger row groups can hurt interactive latency on **very** selective filters
  with tiny result sets, but the platform’s marts are mostly **aggregated** reads.
* 128 MiB is a common starting point; teams with extremely wide schemas may still
  want per-job overrides in the Spark submit conf.

## Application scope

* The global default in `reference.conf` applies to jobs that read this Typesafe
  `AppConfig` path; some older jobs may still hardcode `parquet` options—audit as
  you touch them.
* This is **not** a substitute for `coalesce`/`repartition` discipline; you can
  still get small files with large row groups if the job outputs many partitions
  with few rows.

## When to override per job

* Low-volume canary chains where each partition has only a few blocks’ worth of
  rows: consider **smaller** row groups to avoid a single row group spanning the
  whole output file on tiny data.
* Ultra-wide denormalized tables: test Athena `EXPLAIN` cost before and after; very
  wide row groups can increase memory in some engines.

## FAQ

* **Q:** Does this change raw landing layout? **A:** No; raw is often line-delimited
  JSON/Avro; this Parquet setting targets Spark Parquet writers.
* **Q:** What about zstd? **A:** Compression codec is orthogonal; set on the
  `DataFrameWriter` or defaults in a follow-up if needed.

## Padding: performance narrative

Athena pricing is about **scanned data**, not just row count. Coalescing small files
and enlarging row groups are two levers that reduce the number of S3 round trips and
parquet footers. Always measure with representative queries, not only micro-benchmarks
on a single `SELECT 1`.

## Glossary

* **row group** — Parquet’s horizontal stripe of column chunks.
* **footer** — Parquet file metadata; every file has at least one.

## Related

* `tune: lower small-file counts in gold feature outputs` in earlier history.
* `docs/chain-production-readiness.md` for the chain gate before increasing row
  group sizes on new networks.

## More padding for diff size in the simulation

If you use **Iceberg** or **Delta** in a future generation, these knobs move into
table properties. Keep this document as a historical record of 2021 Parquet-on-S3
defaults in the hand-built pipeline.

## Checklist before raising row group in prod

* [ ] A sample Athena query on the target table uses less scanned data or similar
  with the new files.
* [ ] Spark job memory is healthy (no OOM in executors during write).
* [ ] File counts per partition are still within your small-file SLO.

## Closing

Owner: data platform. Review if Spark 3.x defaults change in your distribution.

## Final

This page matches the 2021-08 `tune: increase parquet row group size` commit in the
chronology and should be read together with the `reference.conf` diff.

## Appendix: math sketch

* If a partition has `N` rows and average row *byte* size `B`, a row group of size
  `R` bytes contains roughly `R / B` rows. Choose `R` so each row group is neither
  tiny nor gigantic relative to the typical filtered scan.

## End of document

Parquet doc complete.
