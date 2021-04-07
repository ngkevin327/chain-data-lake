# Bronze To Silver Data Contracts

Bronze and silver layers intentionally serve different purposes.

## Bronze

- stays close to source payload shape
- preserves replay-friendly fields and raw payload access
- partitions by chain and ingestion date

## Silver

- normalizes identifiers and business keys
- enriches transactions and blocks with curated fields
- is intended for stable analytical consumption

## Contract expectations

- field naming should become more consumer-oriented in silver
- null handling should be explicit
- partitioning should remain consistent enough for targeted rebuilds
