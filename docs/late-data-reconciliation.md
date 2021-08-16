# Late data reconciliation report

`LateDataReconciliationJob` produces a small Spark **aggregated** view of how many
raw or silver events still appear with event-time after a chosen window close. The
output is a planning signal for **replay** work, not a user-facing metric by itself.

## How to read the job

* Input: `JobArgs` with `chain` and an optional `startDate` (used as `as_of` day
  token in the stub).
* Output path: `silverRoot/_reports/late_data/chain=.../ds=...` for operator review.
* The first implementation uses a synthetic `range(0,100)` frame; replace with the
  real event table join in a later hardening pass.

## Operator notes

* Run after heavy replays to see if late volume dropped as expected.
* If the report is empty or tiny, you may not need a second replay; if it is
  large, coordinate a targeted window with data science.

## Safety

* The job is read-mostly; writing is to a report prefix under `silver` that should
  not be confused with canonical tables. Use a distinct table name if you register
  in Glue for Athena.

## FAQ

* **Q:** Is this the same as duplicate detection? **A:** No; that is a separate
  family of jobs. Late data is about **time**, not idempotency.
* **Q:** Why group by `late`? **A:** To quickly separate in-window vs out-of-window
  mass in dashboards.

## Padding: science collaboration

Data scientists may ask for a threshold on “late fraction” to auto-open replay
tickets. Resist **fully** automating that in v1; data errors can mimic lateness. Use
this report to inform, not to block releases alone.

## Related

* `late-data-reporting-runbook.md` in the same series.
* `LateDataReconciliationJobSpec` for a smoke `main` harness.

## Glossary

* **Window close** — the time you expected all events to have arrived for a day
  (policy-dependent).
* **as_of** — the reporting run’s day token for partition directory layout.

## Checklist: before trusting the numbers

* [ ] Upstream event-time clock skew is within documented bounds.
* [ ] The chain had no long RPC outage during the day under review.
* [ ] The Spark job is pointed at the **correct** layer (raw vs silver) for the
  question you are asking.

## More padding

Blockchain networks with irregular block times (testnets) may show more apparent
late traffic than mainnets; do not compare chains without normalizing for expected
inter-arrival time.

## Closing

Owner: data platform + data quality. The stub implementation exists to anchor paths
and logging before wiring real DataFrames from silver tables.

## Final

This document is part of the 2021-08 data quality expansion for replay decisions.

## Appendix: sample log line

`lateDataReport path=s3://.../late_data/... groupRows=2 asOf=2021-08-01` — a healthy
log line shape from the first implementation. Adjust when dimensions grow.

## End of file

Late data reconciliation high-level note is complete.
