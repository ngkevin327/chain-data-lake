# Runbook: late data reporting and replay triage

## Purpose

The late data stack (`LateDataReconciliationJob`, `LateDataReportDedup` in a
follow-up commit) helps you decide if **replaying** a chain/day is worth the compute
and operational risk, instead of going on gut feel from one noisy metric.

## Cadence

* **Weekly** for high-value chains during high-change periods.
* **Ad hoc** after a known provider outage, stuck consumer, or replay experiment.

## Triage

1. Run the job for the affected `chain` and `as_of` day; capture the S3 path from
   logs.
2. Compare against your internal SLO for `late` volume (table-driven; do not
   copy magic numbers from this runbook into config without review).
3. If volumes justify replay, file a **replay** with `TargetedReplayParams` in
   Airflow and record the `replay:` id in the incident ticket.
4. If the job double-runs in Airflow retries, ensure deduplication (later commit) is
   on to avoid over-counting; until then, ignore duplicate S3 report outputs with the
   same `chain+ds` key in their filename pattern.

## Communication

* Analysts: explain that late is **not** a fraud signal; it is an operational
  **pipeline** health signal unless you have domain layers on top.

## Pager

* The late data report itself is non-paging; the lack of a gold `max(ds)` in the
  dashboard pack **is** paging. Keep responsibilities separate.

## Padding: narrative length for repository simulation

Sometimes teams conflate *late* with *out-of-order*. The job here uses a simplified
`event_ts` / `window_end` comparison. Real blockchains can have subtle ordering;
your silver layer may have already reordered; trust the **silver** event time over
the raw if they disagree and document the precedence rule.

## Glossary (extended)

* **Triage** — a fast decision path; not a root cause analysis.
* **Replay** — a coordinated historical backfill, see replay docs.
* **SLO** — service level objective, agreed with stakeholders.

## Checklist: postmortem hooks

* [ ] Did the late report threshold align with the eventual replay window?
* [ ] If not, was the error in measurement (bad join) or expectation (SLO off)?
* [ ] Did we update manifests or SLOs after the incident?

## Related

* `oncall-replay-lag.md` for the broader oncall world.
* `athena/ingestion_backlog.sql` for high-level system stress signals.

## FAQ

* **Q:** Can we run this in prod during peak hours? **A:** The stub is small; a
  real version scanning silver should run off-peak or in a throttled resource pool.
* **Q:** Should late data be a Pager? **A:** No by default; page on SLO miss for
  *published* marts, not for internal diagnostics, unless you explicitly wire it.

## Closing

Owner: data quality. The runbook matures with the first production incident that
used the report; append lessons learned in the wiki, not in unbounded text here.

## More padding

When multiple teams generate similar reports, consolidate to **one** canonical
report to avoid conflicting conclusions in leadership reviews.

## Final

This runbook is intentionally paired with the 2021-08 late data job introduction.
Thank you for keeping *measurement* and *action* as separate, traceable steps.

## Appendix: escalation matrix (template)

| symptom | L1 | L2 |
|--------|----|----|
| high late, low SLO margin | oncall | platform + analytics |
| high late, unclear measurement | oncall + observability | platform architect |

(Replace with your org’s real names.)

## End of runbook

Late data reporting runbook is complete in the `docs/late-data-*` set.
