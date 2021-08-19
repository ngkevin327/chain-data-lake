# Critical dataset alert policy

`CriticalDatasetAlertThresholds` encodes a conservative, opinionated first pass at
distinguishing **P0 financial-grade** transaction-like datasets from
experimental/alpha marts. Integrations read these numbers in Slack, PagerDuty, and
email formatters; keep the logic centralized.

## Rationale (2021-08)

* `transactions` and `token_transfers` feed revenue-facing dashboards. Lag above
  ~50k messages for sustained periods almost always prefigures analyst-visible
  drift.
* Long-tail datasets can be noisier; 500k lag may still be under SLO during chain
  spikes, so the warn threshold is higher to avoid false pages.

## Fields

* `maxLagMessages` — soft ceiling; combine with your Kafka exporter units.
* `minErrorFreeHours` — for batch summary checks; not every environment emits the
  same hourly rollup.
* `pagerEchoSuppressMinutes` — per-table dedupe; tune if your paging vendor already
  deduplicates.
* `usePagerForLag` — convenience boolean for routing; keep pure (no I/O) so tests
  are trivial.

## FAQ

* **Q:** How do I add a new "critical" dataset? **A:** Add it to the `Critical`
  private set, update tests, and broadcast to oncall. Avoid dynamic configuration
  here in v1; a future commit may load YAML.
* **Q:** Multi-chain? **A:** The API is per dataset *family* string today; for
  per-chain SLO, extend with `(chain, dataset)` in a later design.

## Padding: governance narrative

Alert thresholds are product decisions, not just engineering. When a chain grows
10x, revisit both consumer capacity **and** pager sensitivity with stakeholders.

## Related

* `oncall-replay-lag.md` and `alert-renderer.md` in the same operational series.

## Glossary

* **P0** — revenue or compliance-impacting visibility.
* **SLO** — what "healthy" means for lag/freshness.

## More padding

When ML teams run overnight training jobs, lag spikes that do not impact curated
marts can still be scary on dashboards. Pair numeric thresholds with **failure
class** annotations from Airflow in the same alert.

## Checklist: changing thresholds in prod

* [ ] Document the change in a ticket with a graph link to the last incident.
* [ ] Post in the analytics channel; collect feedback for 1 business day when
  possible.
* [ ] Verify paging vendor does not re-open resolved incidents for the new dedupe
  minutes value.

## Closing

Owner: data platform + SRE. Review if consumer architecture moves from per-chain
JVMs to a shared-pool design.

## Final

This file supports the 2021-08 alert policy commit for high-value chain datasets and
stays intentionally short of automatic ML-based anomaly detection, which the team
may explore later with guardrails.

## End

Critical dataset policy documentation is complete in the `docs/critical-...` series.

## Appendix: sample table

| dataset         | max lag (msgs) | pager?                  |
|-----------------|----------------|-------------------------|
| transactions    | 50,000         | if sustained over cap   |
| long-tail mart  | 500,000        | warn-only default       |

(Numbers illustrative; use code as source of truth.)
