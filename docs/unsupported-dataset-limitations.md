# Known limitations — unsupported or partial datasets

The platform’s multi-chain design does not guarantee every dataset is available
on every network. This page lists intentional gaps to keep roadmap work visible.

* **Token transfers on new chains** may trail blocks/transactions if parsers are
  still in QA; manifests stay `layer = silver` and `audience-tags` may omit
  `analyst` until promoted.
* **Event-level or trace-level streams** are out of scope for the current bronze
  contracts; anything beyond blocks, transactions, and token transfers is
  “unsupported” unless a manifest and parser pair exists in `main`.
* **Sub-hourly gold aggregates** (beyond the hourly / daily marts) are
  best-effort and not covered by the standard freshness SLO; treat them as
  experimental in discovery.
* **Re-identified or enriched addresses** (labels, cex flags) are not in core
  tables; downstream teams must keep those joins in their own bounded datasets.
* **Testnets** are excluded from production topic bindings even if a parser
  sample exists; operators must not point production jobs at them without a
  dedicated manifest and bucket prefix review.

## Process

* Unsupported networks should still have a `capability` note in the chain
  registry (when present) so that Airflow factories do not build tasks by
  default.
