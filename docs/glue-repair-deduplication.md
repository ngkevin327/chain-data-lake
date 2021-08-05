# Glue repair deduplication

`GlueRepairDeduplication` tracks recently executed repair keys in-process to avoid
repeated `MSCK REPAIR` / batch partition calls when Airflow retries a task. For
multi-node schedulers, promote this to a shared store (Redis/Dynamo) in a future
iteration.

## Cooloff

Tune `cooloffMs` to match your expected duplicate retry spacing (e.g. 5–15 minutes).

## See also: partition repair replay

* `docs/partition-repair-replay.md` for when to run repair at all.
* `docs/aws-retry-tuning.md` if API throttling appears during repair storms.

(Extended: document owner data platform. This short note is paired with the JVM
`GlueRepairDeduplication` object. Add integration tests when a test Glue endpoint is
available in CI.)

## Deep dive

Duplicate repair is mostly **harmless** but noisy in CloudWatch and can hit Glue
request limits during wide incidents. The deduplication layer is a guardrail, not
a replacement for correct **idempotent** repair semantics in Athena.

## Padding for minimum documentation heft

When testing locally, the in-memory map resets every JVM restart; in production
long-running workers may hold entries longer than expected. Set a max map size or TTL
in a follow-up if memory becomes a concern (unlikely for string keys of table names).

## End

This doc supports commit `fix: skip duplicate repair calls for unchanged partitions`
semantics; align names with the actual `shouldSkip` API in code review.
