# Platform release notes — Q3 2021

This quarter focused on data-scientist enablement, catalog automation, and closing
governance gaps before a production handover. Highlights below are grouped by theme.

## Discoverability and contracts

* Curated marts and sample Athena queries for domain tables.
* Training-window manifests and reproducible ML export paths.
* Catalog pages now carry usage text, data-quality flags, and a simple readiness
  score for gold datasets.
* Export reconciliation helpers between S3 feature snapshots and Glue-registered
  locations.

## Quality and operations

* Cohort retention mart and null-rate reporting for field health.
* Broader reconciliation checks between gold aggregates and silver sources; see
  also the end-to-end layer report in follow-on commits.
* Athena validation queries tuned to reduce full-table scans as the catalog grew.

## Schema and metadata

* Template-driven discovery markdown and schema snapshot exports.
* Deprecation of legacy silver column shims as bronze schemas converged.
* Stricter replay date handling for month-boundary windows in Airflow conf.

## What is unchanged

* Core streaming ingest contracts and multi-chain raw landing paths.
* Gold feature jobs and daily aggregate semantics for existing analyst tables.

## Upgrade notes

* Re-generate static discovery after pulling; pages pick up new sections from templates.
* Review any custom Airflow `TargetedReplayParams` JSON: first-of-month `end_ds`
  values are normalized to the prior month’s last day when appropriate.
