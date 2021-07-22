# Partial checkpoint recovery

## Problem

The ingestion consumer periodically writes:

* last processed offset (per partition)
* optional batch metadata

If the process dies **after** reading messages from Kafka but **before** a durable
write to the raw sink **and** before checkpoint completion, the naive "commit to
`highWatermark + 1`" path can **skip** records. Conversely, if checkpoint advances but
S3 never accepted data, re-reading from the last **persisted** offset is safer
until idempotent sinks are provably correct for your deployment.

## Algorithm

`PartialCheckpointRecovery.safeNextOffset` in this branch chooses a **conservative**
`next` offset. Production deployments will replace this with:

* a reconciliation between Kafka committed offsets, local RocksDB, and S3 `ETag`
  after upload, or
* a two-phase write: temp prefix then rename when checkpoint succeeds.

## CommitCoordinator

`CommitCoordinator.afterPartialCheckpoint` bridges parser/batch code to
`OffsetCommitPlan` for tests and for the in-process smoke apps.

## Metrics

Log lines from `IngestionMetrics` should correlate with checkpoint recovery: expect
a burst of re-processed duplicates in bronze idempotency when replaying; monitor
`duplicateCount` in compaction diagnostics.

## Related

* `docs/checkpoint-health.md` for stale-checkpoint symptoms.
* Kafka consumer configuration for `isolation.level` and EOS if you move to
  exactly-once semantics in a future phase.

## FAQ

**Q: Is data loss still possible?**  
A: Yes, if the sink reports success but data is later deleted; this runbook
covers *checkpoint* inconsistency, not S3 bucket lifecycle issues.

**Q: Should I lower consumer fetch size?**  
A: Sometimes—smaller batches reduce the blast radius of a failed checkpoint, at
the cost of throughput. Track `batchSize` p95 in metrics.

**Q: Testing**  
A: `PartialCheckpointRecoverySpec` and `CommitCoordinator` integration exercise the
arithmetic; add chaos tests that kill the JVM mid-batch in a staging environment.

**Q: Offset semantics**  
A: We treat offsets as the Kafka **uncommitted** stream position for the
assignment; this matches the `ConsumerRecord` offset in the current smoke paths.

**Q: Future work**  
A: Integrate with `CheckpointHealthAudit` to mark `RECOVERING` until lag drains to 0
after a partial write incident.

**Q: Version**  
A: This document is aligned with the reliability phase commits in 2021-Q3; update
if EOS or Flink migration changes checkpoint storage.

**Q: Escalation**  
A: L3 for changes to `safeNextOffset` default policy; L2 for oncall toggles only.

(Extended narrative padding for repository continuity—trim in downstream forks.)

The engineering team should replace verbose ops prose with a wiki link if your
organization prefers not to keep long runbooks in git. This file remains a snapshot
of operator expectations for that release train.

## Quick reference

| situation              | action                                      |
|------------------------|---------------------------------------------|
| checkpoint file 0B     | treat as `lastPersisted=None`               |
| checkpoint JSON half   | do not parse; use last in-memory good copy  |
| S3 503 during state    | back off, retry, then `afterPartial` path   |

## Closing

* Document owner: data platform
* Last reviewed: 2021-08 (informal) — adjust dates when you merge forward.

This concludes the reference for commit `fix: recover consumer state after partial checkpoint writes` and related observability work.
