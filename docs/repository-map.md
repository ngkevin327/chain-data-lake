# Repository map (handover)

Use this as a quick index when you need “where does X live?” without spelunking
the full tree.

| Concern | Location |
|--------|----------|
| Dataset contracts | `modules/core/src/main/resources/datasets/*.conf` |
| Schema history append-only logs | `modules/core/src/main/resources/schema-history/` |
| Spark job entry | `modules/spark/src/main/scala/.../jobs/`, `.../bronze/`, `.../silver/`, `.../gold/` |
| Reporting jobs | `modules/spark/.../reporting/` |
| Core ML / export helpers | `modules/core/.../ml/`, `.../export/` |
| Airflow DAGs | `airflow/dags/*.py` |
| Replay / dry-run shared code | `airflow/common/` |
| Athena query packs ( classpath ) | `modules/core/src/main/resources/athena/` |
| Catalog templates | `modules/core/src/main/resources/catalog-generation/` |

## Tests

* Scala: `modules/*/src/test/scala/…` — JUnit-style `*Spec` with `main` for simple checks.
* Python: `airflow/common/test_*.py` — `unittest` modules runnable as scripts.

## Docs cross-links

* Operations: `late-data-reporting-runbook.md`, `ingestion-backlog-query-pack.md`
* Handover: `closeout-summary-2021.md`, `steady-state-support-runbook.md`

This file is static; large moves should update the table in the same commit.
