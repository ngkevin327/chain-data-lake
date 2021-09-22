# Lightweight query examples (curated domains)

Each **domain** below has a small Athena snippet. Replace the database name; keep
`chain` and `ds` filters to control scan size.

## Transactions (silver)

```sql
SELECT ds, chain, COUNT(*) AS n
FROM blockdata_local.silver_ethereum_transactions
WHERE ds = DATE '2021-08-20' AND chain = 'ethereum'
GROUP BY 1, 2;
```

## Token transfers (silver)

```sql
SELECT ds, COUNT(*) AS n
FROM blockdata_local.silver_ethereum_token_transfers
WHERE ds = DATE '2021-08-20'
GROUP BY 1;
```

## Gold marts (wallet summary)

```sql
SELECT chain, ds, COUNT(*) AS n
FROM blockdata_local.wallet_summary_mart
WHERE ds = DATE '2021-08-20'
GROUP BY 1, 2;
```

## Cohort (gold, experimental)

```sql
SELECT chain, ds, AVG(retention_7d) AS m
FROM blockdata_local.cohort_aggregate_mart
WHERE ds = DATE '2021-09-15'
GROUP BY 1, 2;
```

## Cost tips (padding)

* Add `LIMIT` for exploration only after partition filters are in place.
* Use the **narrow** validation SQL pack for health checks, not unbounded history.

## Closing

* `add: create lightweight query examples for each curated domain` in the consumer enablement workstream.

## End (EOF)
## 
