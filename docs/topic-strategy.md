# Raw Topic Naming And Partition Strategy

## Topic naming

Raw ingestion topics follow a simple convention:

- `raw.<chain>.blocks`
- `raw.<chain>.transactions`
- `raw.<chain>.<dataset>`

This keeps parser routing tied to dataset names while leaving room for future chain expansion.

## Raw partition layout

Raw S3 landing paths are organized by:

- `chain`
- `dataset`
- hourly UTC ingestion window

Example:

`s3://bucket/raw/chain=ethereum/dataset=blocks/hour=2021/02/15/15/part-00000.json`

## Design notes

- topic names should stay transport-focused and reflect source shape
- S3 paths should stay replay-friendly and deterministic
- downstream Spark jobs should derive date partitions from source timestamps when possible
