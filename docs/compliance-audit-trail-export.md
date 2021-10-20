# Final audit trail export (manifest and schema history)

`ComplianceAuditTrailExport` assembles a minimal JSONL bundle per dataset that
captures the **active manifest** summary and every line in the
`schema-history/*_history.log` resource, if it exists. The file is designed for
off-site archives and governance reviews, not for interactive search.

## Usage

* Load a `DatasetManifest` through `ManifestReader` as usual.
* `exportBundle` → `renderJsonL` → `writeJsonL` to land on a controlled NFS or
  S3 path in the compliance account (bucket policy and SSE are out of scope here).

## What is in each row

* `kind=manifest` — a single-line projection of the core manifest fields
  (including owner after the defaulting fix in catalog generation).
* `kind=history(0..n)` — one row per line of the log file, preserving the exact
  text the schema team appends for version bumps and rollbacks.

## Residency

* JSONL is UTF-8; for EU residency rules, re-encrypt the object in your secure
  landing bucket before the archive hop.

## Rotation

* Treat each export as a **full snapshot**; the pipeline does not delta-pack
  history. Schedule weekly for stable datasets, daily during migration windows.
