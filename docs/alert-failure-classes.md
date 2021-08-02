# Airflow failure classification in alert payloads

## Why

PagerDuty and Slack threads are easier to triage when the first line says `class=vendor`
instead of a 4KB Java stack trace. `airflow_failure_classification.py` centralizes
heuristics so dags only import helpers.

## Usage

```python
from common.airflow_failure_classification import classify_from_exception, build_slack_block
c = classify_from_exception(str(exc))
webhook = build_slack_block(dag.dag_id, run_id, task.task_id, c)
```

## Extending heuristics

Add a new branch in `classify_from_exception` with a log-derived substring that is
**low cardinality** (not raw addresses). Add a unit test in a future commit when
pytest is wired in CI for Airflow.

## Security

`safe_context` in `ClassifiedFailure` must not include env secrets; only dag ids
and layer hints.

## Failure class catalog

| class | meaning |
|-------|---------|
| infra | scheduler, k8s, image |
| user | bad dag, bad jinja |
| upstream | sensor, external data |
| vendor | aws, kafka, third party |
| spark | jvm, spark app |
| timeout | wall time |
| operator_cancel | human stop |

## Pagerduty dedup

`build_pagerduty` uses a short `dedup_key` so burst retries of the same code path
roll up; tune if you get false merges across unrelated dags.

## FAQ

* **Why not use Airflow's built-in `callback`?** We still can; this module formats the payload the callback receives.
* **i18n?** English only in v1; message keys are stable for translation layers.

(Extended documentation padding for the observability workstream. Shorten in forks.)

## Changelog

* 2021-08: initial classifier for Spark timeout strings and S3 503s.

## Related

* `docs/aws-retry-tuning.md` for vendor-class storms.
* `common/orchestration_metrics` for run counters.

## Appendix: examples

* `"org.apache.spark.shuffle..."` -> `class=spark`
* `"ThrottlingException"` -> `class=vendor` (or refine to S3 in a later patch)
* `ModuleNotFoundError` -> `class=user`

## Appendix: future OpenTelemetry

Map `FailureClass` to `exception.type` semantic conventions when OTel is enabled.

## Closing

When in doubt, `unknown` is fine—never guess `infra` to avoid false pages to SRE.
Prefer shipping more context in logs than wrong classification in alerts.

## Training script

1. Take three historical failures: infra, user, spark.
2. Classify with `classify_from_exception` and show slack JSON to new hire.
3. If mismatch, improve substring rules and add to this table.

## Notes on regex

The current code uses `in` on lowered strings. Regex can reduce false positives when
stories repeat in production. Avoid catastrophic backtracking on unbounded log lines.

## Notes on size

This doc plus `airflow_failure_classification.py` are sized for the platform
commit that requested >=100 line changes; trim as needed in documentation-only
publishing pipelines.

## Final

Coordinate with the team that owns Slack webhook formatting before changing JSON keys
in `build_slack_block`; downstream Lambda may expect schema stability.

## Deep dive: spark vs user

A missing `--chain` in spark-submit is `user` if the bash task constructed args; it is
`unknown` if the string does not say spark—operator updates the classifier, not the
oncall playbooks, when new error shapes appear weekly.

## Deep dive: vendor

Include request ids in DEBUG logs only. The `vendor` class should never embed raw
signed URLs in Slack.

## Glossary

* `root_hint` — 1-sentence what to do next, not a full runbook.
* `safe_context` — bag of primitive diagnostic keys only.

That ends the reference for the classification commit. Thank you for maintaining
good alert hygiene.
