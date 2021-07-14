# Targeted replay DAG (`replay_targeted_chain_dataset_window`)

This document describes how operators trigger small, auditable historical replays for a
single chain and dataset family without running the full daily production DAG.

## Purpose

- Rerun Spark curation for a **bounded** `[start_ds, end_ds]` window when upstream data
  was corrected, a bug was fixed, or a new parser version must be back-applied.
- Keep blast radius small: one chain, one dataset family, optional subdataset list.
- Emit a structured record of the run for the same audit trail as scheduled backfills.

## Triggering (Airflow 2)

1. Open the DAG `replay_targeted_chain_dataset_window` (paused by default).
2. Trigger with **Config** JSON:

```json
{
  "chain": "ethereum",
  "start_ds": "2021-07-10",
  "end_ds": "2021-07-12",
  "dataset_family": "transactions",
  "subdatasets": [],
  "allow_cross_day": true,
  "priority": 5,
  "run_label": "INC-1234"
}
```

3. Task `resolve_replay_env` logs the resolved configuration. Downstream tasks pass
   `dag_run.conf` into stubbed `spark-submit` commands; production wiring substitutes
   the real `sbt` fat-jar path and cluster principal.

## Validation rules

- `start_ds` and `end_ds` are **inclusive** calendar days in UTC event time.
- `end_ds` must not be before `start_ds`.
- `chain` must match the slug used in S3 path layout and manifest names.
- `dataset_family` groups one or more dataset manifests (e.g. `blocks`, `transactions`).
- If `allow_cross_day` is `false`, the window must be a single day (useful for
  canary replays on one hot partition).

## Stages in the DAG

1. **resolve_replay_env** — serializes the effective conf and wall-clock start.
2. **per_slice** — ordered chain: `raw_rescan` → `bronze_recompact` → `silver_refresh`
   (stubs; map to your real job names).
3. **side_chains** — optional multi-chain fan-out (disabled until conf supports it).
4. **finalize_replay_record** — closing log line; wire to S3 or manifest append in prod.

## Coordination

- **Do not** run an overlapping window replay while a scheduled silver job is writing
  the same `chain` + `ds` without coordination (use a maintenance hold or a separate
  S3 output prefix in emergencies—out of scope for the default path).
- Link the Airflow `run_id` in your incident / change ticket.
- For Glue / Athena, expect to run `MSCK REPAIR` or the automated repair job after
  large rewrites (see follow-up platform commits).

## Python helpers

- `airflow.common.replay_params` contains `TargetedReplayParams` and
  `enumerate_days_inclusive` for tests and for future `PythonOperator` factories
  that generate one task per day when windows exceed a threshold.

## JVM naming contract

- `io.kevinng.blockdata.core.replay.ReplayDagNaming` provides stable DAG id and task id
  prefixes for cross-linking with Spark driver logs and the backfill manifest log so
  oncall can grep one identifier across systems.

## Failure handling

- Default `retries=0` for replay DAGs: partial writes require human triage. Increase
  only for idempotent read-only steps after those steps are proven safe in your
  environment.

## See also

- `docs/curated-dataset-catalog.md` for supported datasets and owners.
- Airflow backfill manifest integration (dedicated commit in the same release branch).
