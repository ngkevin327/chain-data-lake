SELECT chain, token_address, count(*)
FROM silver_token_transfers
WHERE chain = 'ethereum'
GROUP BY chain, token_address
LIMIT 25;
