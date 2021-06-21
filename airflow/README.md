# Airflow dags (layout)

* `dags/raw_ingestion_health.py` — operator checks on Kafka lag and dead-letter rate.
* `dags/curated_bronze_silver.py` — daily window passed into Spark backfill invocations.
* `common/execution.py` — shared `BackfillWindow` and ISO date parsing for `data_interval` bindings.

The Python path should include the repository `airflow/` root when using relative imports
(`common` package).
