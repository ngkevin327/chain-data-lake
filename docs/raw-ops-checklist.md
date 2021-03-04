# Raw Ingestion Operational Checklist

## Before starting

- confirm target topics exist for the chain and dataset
- verify raw, replay, and dead-letter bucket prefixes are configured
- check local or deployed consumer group name

## During execution

- watch batch-size and lag metrics
- confirm dead-letter volume is near zero for healthy runs
- verify raw sink paths are being generated for expected hourly windows

## After execution

- review run summary artifacts
- confirm next offset commit plan is monotonic
- run the smoke test path if parser or sink behavior changed
