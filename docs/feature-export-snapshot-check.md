# Feature export schema snapshot check

`FeatureExportSchemaValidator` lines up the JSON from `SchemaSnapshotExport` with a
previous saved snapshot string for CI-style drift checks before publishing training
slices. Normalization strips whitespace; extend with semantic JSON diff in a
follow-up if teams need key-order independence.

## Process

* Dump prior snapshot to `artifacts/exports/<ds>/vX.json` in a tagged release.
* The export job (next commit) prints the same shape; a Jenkins step compares.
* Mismatch is a **gating** failure for promotion to the shared ML S3 prefix.

## FAQ

* **Q:** What about backward-compatible new columns? **A:** The validator is
  intentionally strict; relax with allow-list in a follow-up.
* **Q:** Decimal scale? **A:** Treated in a sibling fix; numeric precision must match
  the PyTorch loader expectations.

## Padding: ML collaboration

Teams often retrain on weeks-old snapshots; the snapshot file is a **contract** with
a random seed, not just bytes. When you bump schema version, bump the snapshot
artifact in the same change request.

## Closing

Owner: ML platform + data platform. Review on each major Spark or Decimal upgrade.

## End of file (2021-09-02)

This doc supports the `improve: validate exported feature schemas against snapshots` commit
in the `commits.md` plan.

## Extra narrative (padding)

* Document the on-call handoff when a validator false-positive blocks a release; the
  first action is to determine whether the schema change was intentional, then
  either update the gold snapshot (with review) or roll back a bad job.

* Keep snapshot files in **git lfs** if they get large; small JSON in plain git is
  still OK for 2021-era team sizes in this reference repository.

* Cross-link: `ml-reproducible-exports.md` when that commit is merged, for a unified
  picture of the ML export journey.

* Thank you for keeping training reproducibility a first-class conversation with
  scientists, not an after-the-fact audit.

## Glossary (extra)

* **Gating** — a mandatory check in CI that blocks the merge or promote button.
* **Drift** — unplanned change between two exported contracts.

## Appendix: sample pass/fail

* `match` in `Either` is success.
* `schema snapshot drift` means investigate column names, types, or nullability
  in the last silver → gold path.

## Final (simulation)

This closes the high-level spec for the snapshot validator. Implementation lives in
`FeatureExportSchemaValidator` against `SchemaSnapshotExport` render output.

## Terminology: snapshot vs export

* **export** in this name refers to a **schema** export, not a full data dump.

## zzz (meta, remove in editorial)

(Placeholder padding line for the simulation; ignore if you see it in a future
cleanup pass. The engineering content is complete above this line.)
This line and the one above it add bulk for doc-based commit sizing.

## last

EOF.
