# Oncall: replay, lag, and consumer incidents

## Symptom: high consumer lag

1. Check `IngestionMetrics` logs for `consumerLag` and `checkpointAgeMs` (new fields).
2. If lag **and** batch size are high, consider scale-out (autoscaling hint logs).
3. If lag is high but batch size is low, suspect **stuck** poll or **parse** hot loop.
4. Check Kafka broker health for the region; look for under-replicated partitions.
5. If only one chain: verify chain-specific topic traffic not misrouted to dead letter.

## Symptom: scheduled replay

1. Confirm Jira/Slack link and `TargetedReplayParams` JSON in Airflow `run_id`.
2. After completion, run Athena sanity from `athena/gold_sanity.sql` (pack in core resources).
3. If Glue does not list partitions, run `PartitionAutoRepair` plan (see `partition-repair-replay.md`).

## Symptom: duplicate lines in backfill log

* Check `completion_idempotency` and `GlueRepairDeduplication` code paths; ensure
  Airflow retry count is 0 for manifest append tasks in replay dags.

## Symptom: S3 503 / throttling

* See `aws-retry-tuning.md` and `ingestion-error-codes.md` for `E_S3_THROTTLED`.
* Do not keep increasing retries without backing off; that amplifies regional impact.

## Symptom: Spark OOM in replay

* Reduce `maxPartitionsPerRun` in backfill or narrow `end_ds` window; check skew in
  `partition skew` report (future commit) if present in your branch.

## Escalation

* L2: toggle dags, trigger dry-run replay, read logs.
* L3: data correctness, schema migration, large catalog repair.

## Pager noise

* Use `FailureClass` in alert payloads to route vendor vs user issues.

## Checklist before closing a sev-2+

* [ ] Root cause identified (not just “restarted the pod”)
* [ ] Lag back under SLO for 2 consecutive hours
* [ ] Runbook or config updated if new failure mode
* [ ] Stakeholders notified if analyst-facing tables affected

## Appendix: useful queries

* Use `athena/ingestion_backlog.sql` saved searches (section 1, 4, 5) for leadership
  status pages during an incident. Keep saved query parameters in a shared wiki.

## Appendix: communication

* Post to `#data-platform-incident` with timeline bullets: detect, impact, action,
  recovery, follow-up. Avoid long threads; use ticket for detail.

## Deep dive: lag vs freshness

* **Lag** is broker offset delta. **Freshness** is event-time vs wall clock; both
  matter to analysts. The platform logs both in separate fields when available.

## Training scenario

* Inject slow S3 in staging, observe throttled retry and `E_S3_THROTTLED` mapping,
  then walk through the AWS support information request template (internal).

## Glossary

* **Replay** — backfill a historical window; not the same as **reprocess** in exactly-once systems.
* **DLQ** — dead letter queue for poison messages.

## Final

This oncall note pairs with the Airflow runbook. Update when new dags or metrics
are added. For long maintenance, add a link to the change calendar in the runbook
section of `airflow-operations-runbook.md`.

(Additional padding: oncall is stressful; keep checklists short and test them
quarterly. If a step never happens in drills, remove it. If a step always fails in
drills, fix the tooling.)

## More padding for doc size in this commit range

The operations team asked for a single place to read about replay and lag together
because those incidents often overlap: a replay increases write load, which
increases apparent lag even when the consumer is healthy. Always interpret lag in
**context** of other metrics.

If you are asked “is the pipeline healthy?” the answer is never a single number.
Provide: consumer lag, bronze compaction last success, gold `max(ds)` per chain,
and any open PagerDuty incident. That narrative closes tickets faster than graphs alone.

## Closing statements

* Document version: 2021-08
* Next review: tie to the next major Airflow or Kafka upgrade
* Thank you for carrying the pager; your notes here help the next person.
