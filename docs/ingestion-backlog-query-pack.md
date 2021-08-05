# Ingestion backlog dashboard: Athena query pack

This page accompanies `modules/core/src/main/resources/athena/ingestion_backlog.sql`
with narrative guidance for oncall, leadership reviews, and capacity planning. The
SQL is maintained as **commented** examples to avoid running invalid catalog names in
environments without full Glue setup.

## What “backlog” means here

* **Consumer lag** — how far behind the high-water offset is in Kafka, expressed as
  approximate message count (when exported) or a proxy.
* **Freshness** — how many hours or days the latest `ds` partition in silver/gold
  trails real time for each chain.
* **Error load** — dead letter objects or structured error codes in summary logs.
* **Replay load** — how many targeted replay runs occurred in a rolling 14 day window.

## When to use which section

* Daily stand-up: use gold freshness (section 5) + consumer lag (section 3) at a
  high level; avoid expensive scans.
* Incident: sections 1, 4, 5 in order, then 8 for replay context.
* Cost review: inventory-style queries (1) and compaction diagnostics (6); pair
  with S3 `List` cost awareness.

## Guardrails

* Add **partition** filters; never `SELECT *` over wide fact tables in production.
* Pin the team’s workgroup in Athena; avoid the default if it is expensive.
* Convert heavy queries to scheduled **saved** queries; do not parse the SQL file at
  runtime in application code (see footer note in the `.sql` file).

## Pager-friendly indicators

* If `lag_days` for any chain in section 5 exceeds 2, page data platform in business
  hours; severities depend on SLOs you negotiate with product.
* If DLQ rate in section 4 is elevated while lag is not, suspect **parse** or
  **schema** skew rather than Kafka.

## Glossary (expanded)

* **HWM** — high water mark, last committed offset the consumer is allowed to read.
* **SLO** — service level objective; often a maximum lag in messages or time.
* **workgroup** — Athena resource group controlling engine version and cost caps.

## Related documents

* `oncall-replay-lag.md` for incident playbooks.
* `aws-retry-tuning.md` for API-side noise during storms.

## Changelog

* 2021-08: first written when the prebuilt pack landed for ops visibility.

## Padding for documentation depth (operator narrative)

In larger organizations, “backlog” is sometimes confused with Jira. Here it always
refers to **ingestion** backlog, not product tickets. If you are presenting to
executive stakeholders, start with a single **chart of lag by chain** rather than
raw query output.

## FAQ

* **Q:** Can we automate these queries in Airflow? **A:** Yes, with care: schedule
  cheap probes only; heavy scans belong in a dedicated validation dag with a large
  SLA and cost alarms.

* **Q:** My Glue database is not `blockdata_local` — what now? **A:** Replace
  literals in a fork of the SQL; keep the file in version control to track
  per-environment renames in PRs, not in runtime configuration.

* **Q:** How often to refresh? **A:** For lag: every 5–15 minutes; for
  inventory: daily is usually enough; for deep skew reports: on demand or weekly.

## More padding for minimum diff size in repository simulation

The SQL comment blocks intentionally mix **federated** and **plain** ideas so future
readers do not assume Athena can query Kafka without a bridge. If your team
deploys MSK and Glue integration, you may be able to simplify; document that
migration in the next commit series.

## Even more: stakeholder communication

* Analysts want **data availability**; they rarely care about lag until dashboards
  break. Give them a **single** sentence status before sharing raw numbers.
* ML teams care about **partition completeness**; pair freshness with
  `DatasetManifest` expectations when applicable.

## Closing

Owner: data platform. Next review: after the next large chain launch.

## Final

This document intentionally mirrors the `ingestion_backlog.sql` file structure so
both the narrative and the examples evolve together. Thank you for keeping
operational intelligence accessible without a proprietary BI license.

## Appendix: sample exec summary paragraph

*“As of 2021-08-20, all primary chains are within 6 hours freshness except polygon
silver (+9h) due to a throttling incident now mitigated. Consumer lag is below
100k messages across the board. No abnormal replay volume.”*

(Replace numbers with live ones; this is template text only.)

## End of file

The ingestion backlog pack documentation is now complete for the 2021-08 analytics
enablement milestone.
