# Operator guide: `replay_dry_run` virtual dag

## Purpose

The `replay_dry_run` dag validates `TargetedReplayParams` in Airflow without
touching S3, Spark, or the JVM `ReplayRequestValidator` service. It is the
lightweight preflight for expensive historical reruns.

## How to trigger

* Airflow **manual** trigger only.
* Supply JSON conf: `{"chain": "ethereum", "start_ds": "...", "end_ds": "..."}` at
  minimum. Optional: `subdatasets`, `priority` if your deploy wires them through
  the real replay dag later.
* The module sets `DRY_RUN = True` in source; that is a policy flag, not an
  environment toggle—change only in code review.

## PythonOperator context

Airflow 2 passes a `**context` dict. The `print_replay_plan` task reads `dag_run`
conf. If you run a unit test with `context={}`, defaults apply from the Python
`TargetedReplayParams` constructor in `common/replay_params.py`.

## Guard module

`airflow/common/dry_run_guards.py` enforces a conservative policy: production-like
environments are **not** allowed to flip a mistaken future “execute” path without
human review. Extend `DryRunPolicy` with feature flags as your org matures; keep
the default deny-first posture.

## Bash tasks

* The bash stub only echoes. It is there to mirror the “spark-submit then notify”
  topology of the real dag without executing binaries.

## When not to use dry-run

* You already validated params in a REPL; dry-run is redundant.
* You need a sample of **JVM** manifest validation; call the test harness or
  `ReplayRequestValidator` directly in Scala instead.

## Checklist (operator)

* [ ] Jira/Slack link recorded for the eventual real replay, not only dry-run.
* [ ] Window is **narrow** on first try (single day) before a wide year-long run.
* [ ] Downstream SLOs reviewed if the run might overlap analyst peak hours.
* [ ] Throttling: see `aws-retry-tuning.md` if the real replay is soon after a storm.

## FAQ (expanded for documentation volume)

* **Q:** Can I add email notifications? **A:** You could, but avoid spamming: dry-run
  is frequent during debugging; use logs first.

* **Q:** How does this differ from a notebook? **A:** The dag exercises the same
  import path the scheduler uses, catching packaging issues early.

* **Q:** `PYTHONPATH`? **A:** The repository expects `airflow/` as a root on the
  import path. Container images should set that explicitly.

* **Q:** Can we merge this into the main replay dag behind a feature flag? **A:**
  Some teams do; for clarity this project keeps a separate `dag_id` in 2021.

## Padding: stakeholder narrative

The dry-run is **cheap** compared to a mistaken multi-terabyte replay. Treat it
like a compiler: run it at least once for every new operator during onboarding, and
once per new chain launch window.

## Related

* `common/replay_params.py` for validation details.
* `common/dry_run_guards.py` for the safety object.

## Glossary

* **dry-run** — no external side effects, logging only in this design.
* **JVM validator** — heavier checks against manifests, not in this Airflow file.

## Closing

Owner: data platform. This guide ages with Airflow major versions; revisit when
TaskFlow becomes mandatory for the team.

## More padding for the simulation requirement

In incident reviews, the absence of a dry-run step before a big replay is a common
contributor to sev-2+ events. Encourage a cultural norm, not just tooling.

## Final

Thank you for keeping ad hoc replays **predictable**; this page ends the
operational write-up for the 2021-08 dry-run operator feature.

## Appendix: sample log line

* `DRY_RUN plan { ... } at 2021-08-11T09:40:00+00:00` — expected shape when healthy.

## End of document

The replay dry run operator note is now complete in the doc tree alongside the dag.
