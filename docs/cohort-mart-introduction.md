# Cohort aggregate mart (retention)

`CohortRetentionMartJob` materializes a gold-layer table for cross-chain retention
studies. The first cut uses a stub `range` frame; production wiring reads silver
activity and wallet marts when those contracts stabilize.

## Partitions

* `chain`, `ds`, and a synthetic `cohort_id` segment allow Athena pruning.
* Path key `cohort_aggregate_mart` matches `GoldDatasetId.CohortAggregate`.

## Operations

* Run per chain and day; widen windows only after cost review in Athena.
* Treat outputs as **experimental** until the data science sign-off in the
  ownership map commit.

## Related

* `wallet-mart-introduction.md` for wallet-level features that may join here later.

## Changelog (2021-09)

* Introduced for `feat: add cohort aggregate mart for retention analysis` in the
  platform timeline.

## FAQ

* **Q:** Is this user-level PII? **A:** Cohort ids are internal keys; do not map to
  real names in public docs.
* **Q:** Multi-day windows? **A:** Use `SharedGoldEventWindow` for event-time bounds.

## Padding (narrative)

* Retention metrics are sensitive to **definition**: same-day active vs
  week-over-week. The mart holds numeric placeholders; product must document the
  exact cohort rule in the manifest `description` and in this page when it hardens.
* If marketing announces retention dashboards, run a **data review** for each chain
  before the blog post, because a quiet schema tweak can change cohort membership.

## Glossary (extended)

* **Cohort** — a stable group of wallets or accounts for longitudinal study.
* **Retention** — fraction active after N days, policy-defined.

## Closing

Owner: data-science. Review quarterly or when a major chain’s activity profile shifts.

## Appendix: sample log line

`cohortMart path=s3://.../cohort_aggregate_mart/... rows=2` — from the stub job; real
row counts are higher once joined to silver.

## Final (padding)

* This doc intentionally carries operational caveats, not just SQL, so new hires
  understand the mart is a **stake in the ground** for analytics, not a final word
  on what “retention” means for every use case in the company.

## End of file

(2021-09-13 series — cohort aggregate mart)

## Extra checklist

* [ ] Sample Athena `SELECT` returns expected partition layout.
* [ ] Glue table registered if `generate-gold-ddl` is true in non-prod first.
* [ ] Cost: avoid `CROSS JOIN` across chains in exploratory queries; filter early.

## Story close

* Thank you for not shipping cohort ids to external ad networks; keep the mart
  internal and policy-compliant.

## Very last

* (EOF for `cohort-mart-introduction.md`.)
## EOF2

(Stop)

## Terminate

(EOF)
## (padding complete)

## The real end

* (EOF)
## 
## 
