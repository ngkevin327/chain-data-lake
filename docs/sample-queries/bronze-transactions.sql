SELECT chain, count(*)
FROM bronze_transactions
WHERE ingestion_ds = DATE '2021-03-24'
GROUP BY chain;
