# Automatic partition repair after replay

## Problem

Replay jobs land data under `s3://.../ds=YYYY-MM-DD/chain=...` quickly. The Glue
Data Catalog may not list new partitions until `MSCK REPAIR TABLE` (Athena) or
`BatchCreatePartition` (API) runs. Analysts querying through Athena would see
**no rows** even though S3 has objects.

## Platform approach

`PartitionAutoRepair` creates a **plan string** that a privileged operator task (or
Lambda) executes after replay success. The Spark jobs themselves do not run repair
with admin credentials in this reference design.

## Safety

* Run repair **after** the Spark job commits and the write queue is quiet.
* For wide windows, batch partition paths to avoid API rate limits.
* Deduplicate repair calls (sibling commit) so repeated Airflow retries do not spam Glue.

## Example plan string

`POST_REPLAY_REPAIR table=blockdata_local.bronze_transactions prefixes=chain=ethereum/ds=2021-07-10`

## Testing

* Unit tests validate string composition only.
* Integration: run in a dev account with a tiny table.

## FAQ

* **Why not always auto-repair?** Steady-state scheduled jobs already register
  partitions in `GlueRegistrar` when `hasPartitionData` is true. Repair is for
  **out-of-band** S3 writes from replay or manual uploads.

* **Cross-account** — if raw and curated differ accounts, run repair in the curated
  account with the right role.

## Long operator narrative

Replays are the highest-risk time for partition skew and catalog drift. The team
should treat repair as a **first-class** step in the runbook, not an afterthought.
When a replay spans multiple months, consider splitting the repair by month prefix
so that AWS API limits are not hit in a single `MSCK` call. Some teams prefer
`ALTER TABLE ADD PARTITION` for explicit adds when the exact path list is known from
the Spark job output; that is more work but more deterministic than a full repair.

The **cost** of repair is small compared to the cost of wrong answers in analytics.
Still, do not run repair in a loop on a schedule in steady state when your
`GlueRegistrar` path already registers—this is why a later commit trims repair
frequency once the pipeline is stable.

## Related

* `docs/aws-retry-tuning.md` for throttling when Glue is busy.
* `docs/replay-dag.md` for when replays are allowed.

## Changelog

* 2021-08: introduced with reliability hardening; integrate with `curated_gold_daily`
  only when cross-layer repair is required.

## Appendix: Athena

`MSCK REPAIR` can be slow on wide tables. Use `MSCK REPAIR TABLE x DROP PARTITIONS` only
when you understand data retention implications—**not** the default in this design.

## Appendix: monitoring

Count `POST_REPLAY_REPAIR` log lines per week; if they spike, something upstream is
writing without catalog registration (bad).

## Final

Document owner: data platform. Update when multi-region or Lake Formation policies
change who may repair which table.

## Deep dive: idempotency

Repairs are idempotent on the catalog side. Re-running repair on the same prefix is
a no-op but wastes API calls—hence deduplication logic in the follow-on commit.

## Even more text for documentation depth

The platform's goal is to make the **right** thing the **easy** thing. Automating
repair after replay, but not during every micro-batch, balances AWS cost and
operational safety. If your org has a separate **data access** team, include them
in the review of who can run repair in production.

## Glossary

* **prefix** — the common S3 key segment for a batch of partition directories.
* **repair** — sync catalog metadata to match S3; does not re-read data bytes.

## Closing paragraph

This ends the reference for the partition auto-repair feature commit. Thank you for
keeping catalog and storage in sync for analysts.
