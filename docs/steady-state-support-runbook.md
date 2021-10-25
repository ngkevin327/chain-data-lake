# Steady-state support runbook (data platform)

This runbook is for on-call after the main buildout. It focuses on *operational*
actions: triage, mitigation, and when to page platform vs SRE.

## 1. Health at a glance

* **Airflow** — `raw_ingestion_health` and `curated_bronze_silver` green; replay
  DAGs should stay paused unless a ticket requests a window.
* **Kafka lag** — topic lag under SLO for `raw.*.blocks` and `raw.*.transactions`
  (see `docs/ingestion-backlog-query-pack.md` for quick Athena checks).
* **S3 / Glue** — new `ds` partitions land before gold schedule; `MSCK` cadence
  follows `platform.athena.steady-state-repair-min-hours`.

## 2. When to page

* **Sev-1** — bucket or Glue API unavailable, or gold job failure with potential
  data loss for a production dataset in the catalog.
* **Sev-2** — partial chain lag with known upstream cause and mitigation window
  under 2h; coordinate in `#data-platform-ops` first if business hours.
* **Do not page** during `platform.alerting` maintenance blackout for *expected*
  brownout; still log and follow up.

## 3. Replay and backfill

* Use `TargetedReplayParams` JSON in `replay_targeted_chain_dataset_window` conf;
  `normalize_inclusive_replay_bounds` will fix first-of-month end dates.
* After completion, run `airflow/common/test_replay_params.py` in CI or the
  skew report for large token-transfer replays.
* `BackfillChainCoverageVerifier` proves day coverage; attach its log line to
  the change ticket.

## 4. Catalog and consumers

* Discovery is template-driven; if a page looks wrong, check `owner` defaulting
  and `readiness` in `ManifestReader` / `DiscoveryMarkdownGenerator` before
  re-running export.
* New teams follow `docs/consumer-cutover-checklist.md` before support SLAs apply.

## 5. Security and compliance

* **Audit trail** — `ComplianceAuditTrailExport` for periodic manifest + history
  snapshots; store objects in the compliance bucket with standard encryption.
* **PII** — never paste raw addresses into public tickets; use internal incident
  links with redaction.

## 6. Handover from project mode

* Closeout notes live in `docs/closeout-summary-2021.md` (backlog, risks).
* De-emphasize one-off parser fixtures; use maintained Golden JSON only.

## 7. Escalation

* See `docs/ownership-escalation-matrix.md` for the primary/secondary model.
* If multiple chains fail simultaneously, treat as **infra** until proven otherwise.

## 8. Runbook updates

* After every major incident, add a 3-line “what we learned” section here or in
  the linked late-data runbook. Keep this file under 200 lines so on-call can
  read it in one sitting.
