SELECT chain, tx_hash, from_address, to_address
FROM silver_transactions
WHERE chain = 'ethereum'
LIMIT 25;
