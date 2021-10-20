-- Cheap probe: compare per-ds file counts (Glue inventory) to spot skew before Spark count.
-- Replace {database} and {table} for your wallet / transfer mart.
-- Example: use MSCK or partition metadata already in Glue, not a full table scan.
SELECT
  "ds" AS part_ds,
  count(*) AS approx_files
FROM "blockdata_curated".information_schema."partition_metadata_placeholder"
GROUP BY 1
ORDER BY approx_files DESC
LIMIT 20;

-- Operational teams often replace the placeholder with a stats table populated by
-- a nightly small-file report; this file documents intent for the skew job in Spark.
