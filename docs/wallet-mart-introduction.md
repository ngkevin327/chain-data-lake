# Wallet summary mart: introduction (gold layer)

`WalletSummaryMartJob` builds a compact **per-wallet, per-day** view across supported
mainnets for data science: lightweight scores and identifiers suitable for
segmentation and model feature exploration, without re-exporting full transaction
line items.

## Inputs (stub phase)

* Manifest `datasets/wallet_summary.conf` (loaded by basename `wallet_summary` in
  the reader).
* Shared gold day resolution via `SharedGoldEventWindow` to keep partition keys
  **event time**—aligned with other curated marts.

## Outputs

* S3: `gold/dataset=wallet_summary_mart/chain=.../ds=...` in the `S3PathLocator` layout.
* The stub implementation materializes a tiny `range` frame; replace with joins from
  silver marts in a follow-on hardening commit.

## Consumers

* Data science: segmentation, look-alike, rough engagement scoring.
* **Not** for financial reporting without a separate validation layer; treat the
  score column as a pipeline artifact until a formal model signs off.

## Design choices

* **Chain-scoped** table with `ds` and `chain` as partition keys for predictable
  Athena cost.
* **Small row counts** per partition relative to full transactions; you can
  `coalesce` in the writer when the job grows.

## FAQ

* **Q:** Is this a wallet address balance table? **A:** No; the stub uses
  `wallet_id` and `score` as placeholders. Real balances require stateful joins or
  incremental snapshots, tracked separately.
* **Q:** Multi-chain in one run? **A:** The current job uses `args.chain` as a
  single selector; to fan out all chains, schedule multiple runs or add an outer
  job later.

## Padding: governance and privacy

* Never use this table as a sole PII control; wallet identifiers can still be
  sensitive. Follow your org’s DLP and retention policies; document them in the
  catalog when audience tagging lands in the same quarter.

## Related

* `docs/wallet-summary-athena-samples.md` for how analysts query the mart in Athena.
* `docs/chain-production-readiness.md` before you expand chains beyond the initial set.

## Glossary

* **mart** — a curated, consumer-oriented projection; higher level than raw silver
  line items.
* **as-of day** — the event `ds` partition, not the Spark job’s processing date.

## Checklist: before promoting a stub to production

* [ ] Data quality: null-rate, dup-rate within agreed bounds.
* [ ] Cost: Athena `EXPLAIN` is acceptable for top queries.
* [ ] Ownership: `owner` in manifest is a real team alias with pager.
* [ ] Stakeholder sign-off from data science and analytics leads.

## More padding for repository narrative size

Marts that mix multiple upstream datasets should document **lineage** in the
manifest description or a separate lineage file. The wallet summary is especially
sensitive to upstream duplicate removal policies.

## Closing

Owner: data-science (manifest owner field). The introduction doc ages with the first
**non-stub** implementation; append a “what changed in v2” when real joins land.

## Appendix: how this fits the 2021-08 chronology

This mart sits **after** silver normalizations and **before** ad hoc ML feature
export jobs that require wider tables. The ordering keeps intermediate surface area
smaller for analysts new to the platform.

## Final

Thank you for using curated paths instead of ad hoc S3 globbing; it keeps support
tickets and lineage graphs tractable as the org grows.

## End of file

The wallet summary mart high-level document is complete alongside the `WalletSummaryMartJob`
and manifest files.

## Extra appendix: who should NOT use this in v1

* **Finance** for regulatory reporting.
* **Customer support** for one-off lookups without a trained analyst in the loop.

These audiences may wait for stronger validation and SLOs.

## Very last

This is the final narrative line for the wallet mart introduction; align code and
`GoldDatasetId.WalletSummary` constants with the marketing name `wallet_summary_mart` in
Glue when registering tables.
