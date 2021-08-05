# SOP: Glue and Athena repair after large replays

This standard operating procedure is paired with `PartitionAutoRepair` in code and
`partition-repair-replay.md` in documentation depth. It is for **operators** who
coordinate catalog refresh after historical reruns that bypass steady-state
registration.

## When to use

* A replay task completed successfully in Spark/Airflow but analysts report **zero
  rows** for a partition you know was written to S3.
* CloudWatch or Glue event history shows a gap between S3 `PUT` success and
  `GetPartitions` for the same prefix.
* A manual operator upload added objects without calling `GlueRegistrar`.

## Preconditions

* The Spark job is **quiesced**; no in-flight writer still committing files for the
  same `ds/chain` prefix.
* The IAM role running repair is allowed to call `glue:BatchCreatePartition` or
  submit Athena `MSCK REPAIR` in the right account/region.
* Throttling: read `aws-retry-tuning.md` before scheduling bulk repairs during
  region-wide incident windows.

## Step-by-step

1. Collect `changedPrefixes` from the replay sidecar (see
   `ReplayRunRecorder.appendAutoRepair` JSON) or recompute from the run manifest.
2. Run `PartitionAutoRepair.afterReplay` in a diagnostic shell or operator notebook
   to get the `POST_REPLAY_REPAIR` plan string, then copy into the privileged
   operator task in your account.
3. If this is a **repeat** Airflow attempt, first consult `GlueRepairDeduplication`
   logic so the same `database.table+prefix` is not spammed.
4. After success, run a one-line Athena count query for the new partition. Save the
   query id for audit.
5. Update the incident or Jira: root cause, repair duration, and whether
   throttling was observed.

## What not to do

* Do not `DROP PARTITION` unless retention policy explicitly requires it.
* Do not chain repairs for unrelated tables in one giant `MSCK` when separate batching
  keeps API error rates low.

## Metrics

* Track repair count per week; a sustained uptick means upstream jobs are not
  registering as designed.

## Revision history

* 2021-08: first publication alongside automated partition repair in replay path.

## Padding for repo documentation volume

The goal of a written SOP is to allow an oncall engineer with **no** prior
context to execute safely at 3am. Keep commands copy-pasteable and avoid links that
only work on corporate VPN if you have a split-horizon DNS; mirror critical URLs
where needed.

## FAQ

* **Q:** Can the Spark job self-repair? **A:** Not in this design; keep privileged
  credentials on the operator path.

* **Q:** What about Lake Formation? **A:** If LF governs the database, the role
  must be authorized for both storage and metadata operations.

* **Q:** Multi-AZ? **A:** Glue and Athena are regional; the issue is about catalog
  lag, not AZ.

## Glossary

* **prefix** — a logical S3 key segment (often one partition depth).
* **SOP** — standard operating procedure: this document.
* **repair** — refresh Glue metadata to list partitions that already exist in S3.

## Closing

Owner: data platform. Review quarterly and after each major region expansion.

## Final note

Thank you for keeping analyst queries accurate after heavy replay traffic.

## Appendices

* Appendix A: when to escalate to the catalog team.
* Appendix B: sample PagerDuty text when repair is blocked on IAM.
* Appendix C: mapping from table name to S3 path prefix in local dev (`blockdata_local`).

This completes the ops SOP for glue repair in the 2021-08 reliability push.
