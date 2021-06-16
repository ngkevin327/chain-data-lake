# Curated dataset catalog (gold and silver)

| dataset | layer | owner | gold DDL | primary consumers |
|---------|--------|--------|----------|-------------------|
| `transactions` | silver | data-platform | yes (manifest) | analytics, ML |
| `token_transfers` | silver | data-platform | suppressed | experimental |
| `wallet_activity` | gold | data-platform | yes | athena, dashboards |
| `daily_chain_activity` | gold | data-platform | yes | BI |
| `hourly_chain_activity` | gold | data-platform | yes | anomaly models |

`generate-gold-ddl` in each manifest controls whether the Athena external table DDL
is published for a dataset. Silver datasets may leave gold DDL off until a stable
curated contract is agreed with downstream users.

The same manifests feed Glue registration, Spark path layout, and the automated
`SchemaSnapshotExport` so contract drift is detectable in CI and release bundles.

Refresh cadence follows Airflow: raw landing checks, bronze/silver, then gold
aggregates, with per-chain fan-out. See the Airflow dags in `airflow/dags/` for
concrete task ordering and backfill entrypoints.
