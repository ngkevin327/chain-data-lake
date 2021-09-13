# Athena cost: discovery validation

## Intent

Validation queries that run after catalog generation should **not** full-scan
historical partitions. Use the `discovery_validation_narrow.sql` pack: single chain,
single `ds`, or `max(ds)` aggregates with tight `WHERE` clauses.

## Rules (2021-09)

* No `SELECT *` over gold fact tables in CI without at least one partition filter.
* Prefer `approx_distinct` over `COUNT(DISTINCT)` in smoke checks when exactness is not required.
* Cap result sets in scripts; `LIMIT` is not a substitute for partition filters but helps interactive debugging.

## FAQ

* **Q:** What if a table has no `ds`? **A:** Use the narrowest time predicate available; if none, block the check until partitioning is fixed.
* **Q:** Federated query cost? **A:** Out of scope; keep validation in the same workgroup with cost alarms.

## Closing

* Pair with `ingestion_backlog.sql` for operational dashboards; do not mix purposes in one saved query name.

## Padding (EOF)

* This short doc exists so the `tune: reduce athena scan cost in discovery validation queries` commit has a human-readable rationale next to the SQL file.

## End

(EOF)
## 
