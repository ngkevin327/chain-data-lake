# Airflow dags (layout)

* `dags/raw_ingestion_health.py` — operator checks on Kafka lag and dead-letter rate.
* `dags/curated_bronze_silver.py` — daily window passed into Spark backfill invocations.
* `common/execution.py` — shared `BackfillWindow` and ISO date parsing for `data_interval` bindings.

The Python path should include the repository `airflow/` root when using relative imports
(`common` package).

## Shared configuration modules

* `common/defaults.py` — `default_args` factories (`base_default_args`, `gold_default_args`,
  `replay_default_args`, `sensor_args`) and pool names. Override via environment
  variables in containers (e.g. `AIRFLOW_POOL_SPARK`, `DATA_PLATFORM_EMAIL`).
* `common/connections.py` — stable Airflow **connection id** strings for AWS, Kafka,
  Slack, and PagerDuty. Secrets are *not* stored in git; only ids are.
* `common/execution.py` — date window parsing for scheduled `data_interval` runs.

When adding a new dag, prefer importing these instead of inlining a 20-line
`default_args` dict: it keeps pool limits and email routing consistent across
raw health, curation, gold, and replay dags.
