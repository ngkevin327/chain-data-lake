# Airflow operations runbook (block data platform)

This runbook is for L2 oncall and data platform engineers who operate the Airflow
deployment that schedules raw checks, curation, gold, and replay dags. It is **not**
a substitute for the Spark runbooks: see `docs/b-*` and `docs/silver-jobs.md` for job-level debugging.

## Service overview

* **Scheduler** — `airflow scheduler` in Kubernetes; config maps mount `dags/` from git tag.
* **Web UI** — authentication via SSO; role-based dag toggle for pause/unpause.
* **Executor** — `KubernetesExecutor` with per-task pods in production; `LocalExecutor`
  in dev only.

## Dag inventory (high level)

| dag id | schedule | owner pool | when to pause |
|--------|----------|------------|---------------|
| `raw_ingestion_health` | hourly | `kafka_ops` | Kafka broker maintenance |
| `raw_landing_sensors` | daily | `sensors` | Never unless S3 list API globally broken |
| `curated_bronze_silver` | daily | `spark_heavy` | When bronze compaction hot-fix deploy |
| `curated_gold_daily` | daily | `spark_heavy` | When Glue catalog migration |
| `replay_targeted_chain_dataset_window` | manual | `spark_heavy` | N/A (already paused) |

## Manual trigger procedure

1. **Verify** incident ticket and linked Jira/Slack with scope (chain, window, reason).
2. In UI, use **Trigger DAG w/ config**; paste JSON matching `TargetedReplayParams` or
   the silver/gold `params` for scheduled dags.
3. **Watch** first task logs for validation errors (`ReplayRequestValidator` on JVM side
   is mirrored in a future Python short-circuit).
4. On success, append Airflow `run_id` to the change ticket; optional: confirm manifest log line
   in `backfill-manifest.log` or S3 mirror.
5. If **failure** after partial writes, follow `docs/replay-dag.md` and page L3 if
   S3/Athena invariants may be broken.

## Pausing dags (maintenance)

* Use **Pause** toggle, not `airflow dags delete`.
* For coordinated releases, pause `curated_gold_daily` *before* `curated_bronze_silver`
  if the release changes silver schema under gold.
* Post maintenance, trigger a **one-off** catchup only when window is understood;
  unbounded `catchup=True` is disallowed in prod (override not in repo).

## Common failures

* **ExternalTaskSensor timeout** — Upstream `curated_bronze_silver` not finished.
  Check silver Spark jobs; if intentionally skipped, add a stub success or relax sensor to
  `ExternalTaskMarker` in emergency (documented PR).
* **Task pod OOM** — Increase driver memory in spark-submit args inside bash template;
  not an Airflow memory knob.
* **Jinja undefined `dag_run.conf`** — Triggers with empty conf; ensure `default`
  params exist on the dag.
* **Duplicate `run_id` in backfill log** — Should be fixed by `completion_idempotency`;
  if seen, check retry policy on the manifest-append task (must be 0 for non-idempotent).
* **S3 permission errors** in bash tasks — Validate IRSA/role in `common.connections.AWS_CONN_ID`
  and bucket policy for `raw` and `curated` prefixes.

## Log locations

* **Airflow** — CloudWatch or stackdriver; filter by `dag_id`, `task_id`, `run_id`.
* **Spark** — History server in `SPARK_HIST_CONN` (see `connections.py`).
* **Manifest** — `s3://.../ops/backfill-manifest.log` (replicated in dev under temp paths).

## Escalation

* **L2** — Dag toggles, trigger with config, read logs, safe pauses, narrow replays.
* **L3** — Spark job correctness, Glue/Athena repair, data contract, revert migration.
* **SRE** — If scheduler or executor is wedged, not a data bug.

## Links

* `common/defaults.py` for pool and email list env overrides.
* `docs/gold-dag.md` and `docs/replay-dag.md` for per-dag design.
* `docs/curated-dataset-catalog.md` for ownership when paging dataset teams.

## Change process

* Dag Python changes: PR + `airflow dags test <dag> <as-of-date>` in CI.
* New sensor: add integration test in pytest with `reschedule` mode when possible
  to cut worker slot usage.
* New pool: add to this doc table and to Terraform that creates the pool in Airflow metadata.

## Runbook metadata

* **Owner**: data platform
* **Review cadence**: quarterly or after any major release train
* **Test plan**: after Airflow version bump, re-run a dry replay and a one-hour health dag.

## Appendices (operator snippets)

**List paused dags (CLI, container)**:

```bash
airflow dags list -o table | findstr "paused"   # win
# airflow dags list | grep paused
```

**Clear a stuck task (dangerous; use only on zombie pods)**:

* UI → task → **Clear** with downstream optional; add ticket reference.

**Export last run conf as JSON (debug)**:

* UI → run → *Rendered* tab, copy `dag_run.conf` from the template test view.

## Revision history (informal)

* 2021-07 — Initial ops runbook added alongside gold and replay dags; pools centralized.
* Future: add PagerDuty service map once incident routing is finalized.

## Contact

* Primary: `#data-platform-ops` Slack
* Pager: `ONCALL_L2_GROUP` in `common/defaults` (set per env)

## Safety checklist before broad replay

* [ ] Maintenance window or reduced traffic
* [ ] Jira/Slack with chain + window + runbook link
* [ ] Spark cluster capacity (queue depth < threshold)
* [ ] Glue/Athena `MSCK REPAIR` plan for affected tables
* [ ] Downstream teams notified if gold/mart **shape** may change (not just counts)

## Done criteria for closing an incident

* Affected dags in steady state (success in last 2 sched ticks or explicit manual ok)
* Manifest / audit line written if any replay
* Postmortem for sev-2+ within 5 business days

## Notes on secrets

* No secrets in `connections.py` — only id strings. Actual AWS keys in Vault/ASM.
* Rotating a connection: update in Airflow UI, then validate with a one-task dry run
  in `raw_ingestion_health`.

## Performance

* `max_active_runs=1` on `curated_gold_daily` limits overlap; if nightly SLA slips,
  first optimize silver runtime before increasing parallelism on gold to avoid
  S3 throttling and duplicate partition writes.

## Glossary

* **ds** — Airflow `execution_date` logical date (varies by schedule); for daily `timedelta(1)`,
  use `data_interval` in Airflow 2+ for clearer semantics in templates.
* **Replay** — Manual re-execution; never treated as a scheduled `catchup` without approval.

## Final remarks

* Treat Airflow as **orchestration** only: incorrect data in S3 is never “fixed” by
  re-running a dag without understanding the Spark job semantics. When in doubt,
  stop, validate samples in Athena, then proceed with a bounded `replay` window.

That concludes the v1 runbook. Extend with your org’s oncall roster link and
PagerDuty service ids when they are available.
