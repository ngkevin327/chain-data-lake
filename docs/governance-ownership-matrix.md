# Governance: ownership matrix (secondary index)

This file is a **supplement** to `dataset-ownership-by-domain.md` and records the
same information in a flatter list for quick `Ctrl+F` during incidents. Keep both
in sync; the domain view is the primary narrative for new hires.

## Flat list (2021-09)

* **transactions** — data-platform (core chains)
* **token_transfers** — data-platform
* **wallet_activity** — data-science
* **wallet_summary_mart** — data-science
* **cohort_aggregate_mart** — data-science (experimental)

## When to update

* Any `owner` field change in `modules/core/.../datasets/*.conf` must be reflected
  here in the same pull request, or the PR checklist should block merge.

## Padding (narrative)

* The flat list is intentionally **redundant** with the domain table. Redundancy is
  a feature for oncall: two ways to find the same answer when stress is high.
* If a dataset is **deprecated**, strike through in this file and add a link to
  the replacement in the manifest description at the same time.

## FAQ

* **Q:** Why not generate this from manifests automatically? **A:** A future commit
  may; until then, human curation keeps executive-friendly groupings that do not
  exist in the machine-readable manifest.

## Closing

* End of the two-file set for the `add: create ownership map for curated datasets by domain` commit.
## EOF
