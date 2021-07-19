# `curated_gold_daily` Airflow DAG

## Purpose

Runs gold-layer Spark jobs (daily activity, hourly aggregates, wallet activity,
feature velocity) **after** silver curation is healthy for a chain slice. A
sensor on `curated_bronze_silver.silver_ethereum_transactions` (adjust per env)
ensures you do not publish gold stats on top of a failed silver backfill.

## Design notes

* **One chain fan-out** via `dags.gold_task_factory.build_gold_chain_group`: each
  `(chain, jobName)` gets a `BashOperator` with env `CHAIN`, `S`, `E` matching
  the Spark `JobArgs` contract.
* **Jinja** `ds` in env strings binds each schedule to the data interval; extend
  with `next_ds` for `[start, end)` windows that span two calendar days in UTC.
* **Connection id** for AWS (Glue/Athena) is read from `common.connections` so
  the same id is used in this dag and the replay repair jobs.

## Default args

Imported from `common.defaults.gold_default_args`: more retries and higher
`priority_weight` than raw/silver, because gold outputs feed analysts and
training pipelines.

## Failure impact

* Gold job failure: dashboards may show missing rows for `ds` until replay.
* `post_write_athena_ddl` is a stub; in production, wire to
  `DdlTextTemplate.forGoldExternalTable` and skip when `generate-gold-ddl=false`.

## Tuning

* `max_active_runs=1` avoids overlapping `ds` gold passes when silver is slow;
  change only when cluster capacity and S3 list semantics are well understood.
* If `ExternalTaskSensor` is too strict (silver task id renamed), point to an
  `EmptyOperator` join in the silver dag instead.

## Related

* `docs/curated-dataset-catalog.md` for table ownership and DDL flags.
* `docs/replay-dag.md` for ad hoc reruns of gold for a backfilled window.
