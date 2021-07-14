# Replay runs and the backfill manifest log

## Why one trail

Ad hoc replays issued from Airflow and scheduled incremental backfills must land in a
**single** append-only log so security reviews, data governance, and oncall can answer:

- **Who** requested a recompute for a chain and window?
- **When** did the job actually commit?
- **What** window was covered, and was it a slice of a larger operator request?

## Event shape

`ReplayRunRecorder` writes lines compatible with `BackfillManifestRecord` so existing
`grep` and `awk` on `backfill-manifest.log` keep working. The `requestId` is prefixed
with `replay:` to distinguish from scheduled chunk ids.

## Example line

```text
replay:adhoc-uuid    ethereum    blocks    2021-07-10    2021-07-12    replay-submitted airflow:replay_targeted...    2021-07-15T10:00:00Z
```

(Exact tab layout follows `BackfillManifestRecord.toLine` in the JVM module.)

## JSON sidecar

For richer metadata (Jira, Slack thread, multi-dataset subselection), a JSON file is
also written under `replay-runs/<run_id>.json` when the operator enables sidecars in
the driver wrapper. The sidecar is **not** required for minimal compliance.

## Airflow integration

- Task `resolve_replay_env` should log the effective `TargetedReplayParams` JSON.
- The finalization task (or a dedicated `PythonOperator`) should call the JVM or a
  small container that appends the manifest line so the write happens only after a
  successful graph submit—not after every task.

## Correlation keys

- `ReplayDagNaming.manifestLogLineLabel` combines `dag_id` and `task_instance` for
  cross-referencing with Spark `appName` and Kibana.

## Retries and idempotency

- If the manifest append is retried, `completion_idempotency` helpers (Airflow) must
  dedupe the same `replay:runId` to avoid double-booking the window in ops metrics.

## Retention

- Local dev logs may be truncated; production ships the log to an object store with
  WORM or lifecycle policy aligned to your compliance requirements.

## Testing

- Unit tests in `ReplayRunRecorder` (see source) use temp dirs to verify file creation.
- For CI without a filesystem, mock `BackfillManifestWriter` in future iterations.

## Related documents

- `docs/replay-dag.md` — how to trigger the Airflow dag.
- `docs/curated-dataset-catalog.md` — which dataset families are safe to replay
  at full width versus those still experimental.

## Escalation

- If a replay and a production write overlap, stop the **production** path first
  (maintenance window) or narrow the replay to non-overlapping `ds` using
  `subdatasets` and a smaller window.

## Future work

- Push-side webhook to the incident system when a replay of more than N days is filed.
- Optional dual-write to Dynamo for indexed lookup by `chain` + `ds` range.
