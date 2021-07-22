# Checkpoint health audit

Long-running ingestion consumers persist Kafka offsets and optional processing
watermarks to survive restarts. When checkpoint writes slow down or fail silently,
the consumer may **appear** healthy while actually re-reading or skipping data.

## Signals

* **checkpointAgeMs** — wall-clock age since the last successful checkpoint flush.
* **lastCheckpointOffset** — last committed offset for diagnostics (not a substitute
  for broker lag metrics).

## Operator thresholds

| environment | max age before warning | consecutive stale before page |
|-------------|-------------------------|-------------------------------|
| staging     | 120s                    | 3                             |
| production  | 300s                    | 2                             |

Tune via JVM flags or config once wired; defaults are documented in
`CheckpointHealthAudit.evaluate`.

## Relationship to consumer lag

Consumer lag measures broker end offset vs committed offset. Checkpoint age measures
**time since we last wrote** our state. Both can fire: fix the root cause that
blocks checkpoint (S3 slow) vs the one that blocks poll (CPU).

## Logging

`IngestionMetricsEmitter` now includes `checkpointAgeMs` and optional
`lastCheckpointOffset` in structured log lines for shipping to your metrics backend.

## Runbook tie-in

If `STALE_CHECKPOINT` persists, see `docs/airflow-operations-runbook.md` for
pausing downstream dags while you drain or restart the consumer with a clean
checkpoint (coordinated with L3).

## Tests

Unit tests should freeze time when asserting `evaluate`; production code uses
`Instant.now()` for simplicity in this repository snapshot.
