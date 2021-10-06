# Athena / Glue repair cadence (steady state)

`platform.athena.steady-state-repair-min-hours` in `reference.conf` is the
minimum number of hours between `MSCK REPAIR` (or equivalent partition sync)
invocations in scheduled, non-backfill mode.

## Rationale

Once compaction and register jobs are stable, repairing on every run doubles
Glue API traffic without improving day-level correctness. A longer window keeps
curated catalog churn aligned with the actual arrival pattern of new partitions.

## Tuning

* Tighten (lower hours) during new chain or dataset bring-up when partitions
  are sparse and validation runs need fresh metadata.
* Loosen in peak months when the scheduler already touches tables often via
  backfill-driven repairs.
