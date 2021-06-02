-- Daily chain activity row sanity (one row per expected chain+ds in window)
-- select count(*) as rows from blockdata_local.daily_chain_activity
--  where chain = 'ethereum' and cast(ds as varchar) = '2021-05-24';

-- Wallet activity aggregate presence of prefix buckets
-- select chain, count(distinct wallet_prefix) as prefix_buckets, sum(tx_count) as activity
--  from blockdata_local.wallet_activity
--  where ds = date '2021-05-20' group by chain;

-- Feature velocity: non-zero daily rows per chain
-- select chain, count(*) as c from blockdata_local.transaction_velocity_features
--  where cast(ds as varchar) = '2021-05-20' group by chain;

-- Cross-check: gold event_ds partition vs Glue property data_freshness_ds
-- describe table extended blockdata_local.daily_chain_activity;
