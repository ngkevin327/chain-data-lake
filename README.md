# Data Platform — blockchain pipeline

End-to-end pipeline to ingest multiple blockchain networks, land raw data in S3,
build bronze / silver / gold Parquet tables, register them in AWS Glue, and
expose them to Athena, ML feature jobs, and static discovery pages.

## What is in the repo

| Path | Role |
|------|------|
| `modules/core` | Config (`reference.conf`), manifests, Glue/Athena helpers, compliance exports, reconciliation utilities |
| `modules/ingestion` | Kafka consumers, chain parsers, raw S3 sink, DLQ handling |
| `modules/spark` | Spark jobs (bronze compaction, silver normalization, gold marts, reporting) |
| `airflow` | DAGs, replay helpers, dry-run guards, operator metrics |
| `docs` | Runbooks, catalog and consumer guides, release and closeout notes |
| `athena` (under core resources) | Packaged SQL for validation and cost-aware checks |

## How data moves

1. **Ingest** — Producers send `RawEventEnvelope` payloads to per-chain `raw.*` topics; consumers batch and write hourly raw partitions.
2. **Bronze** — Compaction and typing; schema descriptors keep Glue columns aligned.
3. **Silver** — Normalized keys (addresses, amounts, chain id) and joins to blocks where needed.
4. **Gold** — Aggregates, marts, and feature-friendly tables; DDL generation is manifest-gated.
5. **Ops** — Airflow schedules health and transforms; optional targeted replay for bounded windows.
6. **Downstream** — Analysts and ML use Athena, feature exports, and generated discovery markdown.

## Local development

* Set `PLATFORM_ENV` if you need to override the default `local` profile in `reference.conf`.
* See `docs/onboarding-aws-kafka.md` (or equivalent) for AWS credentials and topic expectations.
* Airflow code is import-tested with lightweight stubs; production uses your cluster’s `common` on `PYTHONPATH`.

## Configuration highlights

* **Kafka** — `platform.kafka.topics` holds canonical names; avoid legacy keys removed in 2021-Q4 cleanup.
* **Bronze** — `low-volume-file-threshold` steers compaction on small chains.
* **Athena** — `steady-state-repair-min-hours` throttles partition repair in steady state.
* **Alerting** — `maintenance-blackout-*-hour-utc` pairs with `maintenance_suppression.py` for non-critical pages during known work.

## Quality and governance

* Reconciliation: gold vs silver, full-layer snapshot, export vs Glue for ML snapshots.
* Catalog: template-based markdown, usage text, readiness score, DQF flags when enabled.
* Compliance: JSONL audit trail of manifest + schema history for archive.

## Support

* `docs/steady-state-support-runbook.md` — on-call after handover.
* `docs/ownership-escalation-matrix.md` — who to page for ingest vs infra.
* `docs/consumer-cutover-checklist.md` — for new teams before production dependencies.

## Project state (2021)

The repository tracks a **delivered** architecture: multi-chain ingest, curated
marts, Airflow DAGs, and handover documentation. For remaining gaps and future
work, read `docs/closeout-summary-2021.md`.

## Build

* sbt project at repo root; run `sbt test` (or your CI job) to validate modules.
* Python tests under `airflow/common` use `py -3` on Windows: `cd airflow\common` then
  `py -3 test_replay_params.py` and `py -3 test_replay_dag_id_guard.py`.
