# Project closeout summary — 2021 data platform

## Delivered

* Multi-chain raw ingest with replay windows, dead-letter safety, and operational
  metrics on consumer batch size and lag.
* Bronze through gold Spark stack with manifest-driven configuration, Glue
  registration, and Athena-oriented validation SQL packs.
* Airflow coverage for health, daily transforms, and targeted replay with
  month-boundary fixes in `TargetedReplayParams`.
* Data-scientist enablement: marts, feature export scaffolding, training-window
  manifests, discovery pages with quality and readiness signals.
* Governance: export reconciliation, null-rate and late-data reporting, full-layer
  reconciliation, backfill coverage verifier, compliance JSONL trail.
* Hardening: athena repair tuning, low-volume bronze compaction hints, partition
  skew reporting for token transfers, maintenance pager blackout, duplicate replay
  DAG id guard.
* Documentation: Q3 release notes, ownership matrix, cutover checklist, steady-state
  runbook, this closeout, repository README refresh.

## Known open risks (post-handover)

* Iframe-embedded UIs and third-party oracles are **out of scope**; on-chain
  data remains best-effort vs consensus nodes in incident periods.
* Very large `token_transfers` partitions can still require manual compaction
  when traffic spikes; skew report is a signal, not auto-remediation.
* Static discovery is regenerated from code; if CI skips doc generation, wiki
  links may go stale.

## Suggested next backlog (priority order)

1. Wire real `MSCK` scheduling to `steady-state-repair-min-hours` with CloudWatch
   events instead of implicit batch hooks only.
2. Harden the Athena placeholder in `token_transfer_skew_probe.sql` to use real
   Glue column stats once permissions allow.
3. Add integration tests for `ComplianceAuditTrailExport` with temp dirs instead
   of classpath-only `main` drivers.
4. Consider Prometheus endpoint for `TokenTransferPartitionSkewReportJob` metrics
   to drive dashboards per chain.
5. Expand `topic` inventory automatically from `ChainManifestOverlayRegistry`
   in CI to prevent config drift.

## Team sign-off

* Platform: ready to transition to the escalation matrix in
  `ownership-escalation-matrix.md`.
* Stakeholder analytics: to confirm Athena cost caps after gold mart adoption.

## Archive

* Repository tagged at end of October 2021 timeline; use git history and
  `release-notes-q3-2021.md` for the narrative of capability phases.
