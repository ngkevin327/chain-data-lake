# Bronze Retention And Partitioning

Bronze is a compacted but still source-adjacent layer.

## Retention direction

- raw remains the replay source of truth
- bronze is retained long enough to support repeated silver rebuilds
- compacted partitions should remain date- and chain-addressable

## Partition strategy

- `chain` keeps multi-network reads isolated
- `ingestion_ds` supports narrow daily rebuilds
- hourly raw data rolls up into more queryable bronze partitions
