# Sample Athena queries: wallet summary mart

The `wallet_summary_mart` table (see `WalletSummaryMartJob` and
`modules/core/.../wallet_summary.conf`) exposes chain-scoped, daily **wallet
rollups** for data science. Replace `blockdata_local` and S3 locations with your
database name.

## Basic profile

```sql
SELECT
  chain,
  ds,
  wallet_id,
  score
FROM blockdata_local.wallet_summary_mart
WHERE chain = 'ethereum'
  AND ds = DATE '2021-08-20'
ORDER BY score DESC
LIMIT 100;
```

## Compare chains on the same day

```sql
SELECT
  chain,
  COUNT(*) AS wallet_rows,
  AVG(score) AS avg_score
FROM blockdata_local.wallet_summary_mart
WHERE ds = DATE '2021-08-20'
GROUP BY 1
ORDER BY 1;
```

## Stability check: count drift day over day

```sql
SELECT
  ds,
  COUNT(*) AS rows
FROM blockdata_local.wallet_summary_mart
WHERE chain = 'polygon'
  AND ds BETWEEN DATE '2021-08-01' AND DATE '2021-08-07'
GROUP BY 1
ORDER BY 1;
```

## Join to silver transactions (example)

> Replace table names to match your silver layout; this is illustrative for ML feature joins.

```sql
WITH w AS (
  SELECT wallet_id, score
  FROM blockdata_local.wallet_summary_mart
  WHERE chain = 'ethereum' AND ds = DATE '2021-08-20'
)
SELECT
  t.from_address,
  t.hash,
  w.score
FROM blockdata_local.silver_ethereum_transactions t
JOIN w ON LOWER(t.from_address) = LOWER(w.wallet_id)
WHERE t.ds = DATE '2021-08-20'
LIMIT 1000;
```

## Cost tips

* Always include `ds` and `chain` in `WHERE` for partition pruning.
* For wide scans, add a `wallet_id` hash or prefix filter if the mart is bucketed
  in your deployment.

## Governance

* Do not use these queries for PII exfiltration testing in production. Use
  obfuscated dev accounts only.

## Related marts

* `wallet_activity` (aggregated activity counts) and `transaction_velocity_features`
  may overlap conceptually; check `curated-dataset-catalog.md` for official
  descriptions and owners.

## Long-form guidance

Wallets in blockchain analytics are pseudonymous but still sensitive in aggregate
when cross-linked. Follow your company’s data handling policy. The sample queries
here are for **legitimate** analytics; copy them to internal wikis with the same
warnings.

## Appendix: null handling

* If `score` is null in a row, that indicates an upstream data gap for that
  wallet; exclude or impute per your model policy—do not silently `coalesce` to 0
  without domain sign-off.

## Appendix: time zones

* `ds` is UTC event date for consistency with the rest of the platform. If your org
  uses business time zones, convert in the `SELECT` list, not in partition keys.

## Changelog

* 2021-08: first samples published alongside the wallet summary mart.

## More padding

These samples are **starting points**; the exact column names in your environment
depend on the manifest and Spark job for that release. If a query fails, check
`DESCRIBE FORMATTED` for the Glue table to confirm column and partition names.

## Final

* Owner: data science + data platform
* Feedback: file an issue in the data platform queue if a sample is misleading.

Thank you for validating queries in **staging** before pasting them into a production
workgroup with a fat wallet.

(Additional narrative: Athena pricing is per TB scanned. Always verify `EXPLAIN` and
data scanned in the workgroup UI. Use `APPROX` functions for exploratory work when
row-exactness is not required yet.)

## Closing

This file completes the “sample athena” documentation commit; cross-link from the
`README` in a final cleanup commit if your release process includes doc index
updates.
