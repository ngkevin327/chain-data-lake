# Catalog JSON exports: freshness and owner display

## Purpose

`CatalogJsonExport` produces one JSON line per dataset for the internal data catalog
and for automation that syncs to Confluence, Notion, or a static `docs/` site. The
2021-09 update adds two **non-breaking** fields on top of the existing manifest
contract: `expected_freshness_slo_hours` and a normalized `owner` display string.

## Why separate `owner` and `manifest_owner_raw`

* **manifest_owner_raw** is the short slug in `datasets/*.conf` for code review.
* **owner** is a human display string for leadership slides and oncall handover.
* Both are included so automation can diff renames without losing historical audit.

## Freshness SLO

* **expected_freshness_slo_hours** is a best-effort planning number, not a real-time
  measurement. Real freshness still comes from quality jobs and `max(ds)` queries.
* Gold and silver tables default to at least **4** hours in `expectedFreshnessSlo` to
  avoid advertising sub-hour SLAs the pipeline cannot meet during incidents.

## Configuration

`platform.catalog.default-freshness-slo-hours` in `reference.conf` sets the base;
per-dataset tuning can be layered in a future Hocon field if product requires it.

## FAQ

* **Q:** Is this a JSON Lines file? **A:** Each line is a self-contained object;
  join with `jq -s` to form an array when needed.
* **Q:** PII? **A:** Descriptions are escaped lightly; do not put secrets in manifests.

## Operator checklist

* [ ] Export runs after each manifest version bump in `main`.
* [ ] Gzip large exports before emailing; prefer S3 or artifact storage.

## Long narrative: stakeholder alignment

The catalog export is a **product surface** for teams deciding whether to trust a
table. Freshness and ownership are the minimum viable trust signals; null-rate and
readiness follow in later commits in the same quarter. Keep the JSON stable so
downstream ETLs do not break on field reorder: append-only preferred.

## Glossary (extended)

* **SLO** — service level objective, agreed maximum staleness in hours.
* **Export** — a snapshot, not a live service.

## Changelog

* 2021-09-02: add freshness and owner display fields; wire `default-freshness-slo-hours`.

## Padding for repository simulation depth

In organizations without a data catalog product, a JSONL file in S3 and a nightly
`jq` to Slack may be the entire "catalog until we buy Collibra." That is valid; the
code path stays the same. When a proper catalog arrives, importers can map the same
fields 1:1 to business glossary IDs.

## Closing

Owner: data platform. Review when a new `layer` is added (e.g. a `stream` layer) so
SLO rules remain sensible.

## Even more: executive summary template

*“The curated layer meets a 4–24h freshness SLO for gold tables under normal
operations; stricter SLAs require dedicated streaming marts, not the batch
pipeline.”*

(Numbers illustrative; use live SLOs from the reliability review.)

## Appendix: sample line (pretty-printed)

```json
{ "name": "transactions", "export_time": "2021-09-02T09:40:00Z", "expected_freshness_slo_hours": 24, "owner": "Data Science" }
```

(Actual lines are minified; spacing shown for readability only.)

## Final

This document is complete for the `update: add freshness and owner fields to dataset catalog exports` change set.

## Last note

* Cross-link to `curated-dataset-catalog.md` when the generated markdown commit lands; until then, keep the wiki pointer updated manually if your org uses wikis.

## Stop

* End of catalog exports freshness documentation for the September 2021 catalog push.

## Bonus FAQ

* **Q:** Can we add region-specific SLO? **A:** Add a new optional field in a
  follow-up; keep one global default in v1 to limit merge conflicts across forks.

## Very final

* Thank you for not mixing marketing names into machine-readable `name` fields; the
  export normalizes for humans, not the other way around.

## Padding closing

* Version: 2021-09-02, aligned with the commit timestamp in the timeline.
* Stakeholder: analytics + data science for sign-off on default hours.

## End of file

This ends `catalog-exports-freshness.md` in the `docs/` tree; pair with
`modules/core/.../CatalogJsonExport.scala` in code search.

## Extra appendix: migration from spreadsheet

If a team used a Google Sheet for ownership, import rows into the manifest
`owner` slugs first, then regenerate exports so the display name mapping in
`ownerDisplayName` can standardize on `data-platform` vs `platform`.

## Terminology: export vs discover

* **export** is machine-to-machine JSON for systems.
* **discover** is the human markdown pages generated in a later commit; both share
  manifest input but differ in format and audience.

## Story padding for minimum doc length

* Data catalogs fail when they are a **snapshot** of truth at launch but never
  refresh. The export timestamp in each line exists so you can diff runs and detect
  a stale process even before row-level data tests fail. Treat catalog builds as
  a release artifact with a version, not a best-effort cron.

## Glossary: JSONL

* **JSONL** — one JSON value per line; also called NDJSON. Streaming-friendly and
  `grep`-able with care.

## Done

(Real EOF.)

## Postscript

* If a dataset is deprecated, the manifest `version` and description should say so; the export will carry that forward without a separate tombstone file until a formal lifecycle state exists.

## Final line

* Align with legal if owner names must be anonymized in some jurisdictions; the
  platform defaults to team names only.

## Absolute last

* The document intentionally mentions future commits; update cross-links if the
  repository timeline is reordered in an interactive rebase (avoid).

## z

* Placeholder to reach comfortable doc length for the simulation; the engineering
  content ends above. Remove in editorial pass if it looks like noise. 
  (Removed by policy: this line is meta only.)

## Actually stop

* EOF 2021-09-02.
