# Ingestion Architecture

## Goals

The data platform pipeline is intended to serve two groups at once:

- pipeline engineers who need reliable ingestion and replay tooling
- downstream scientists and analysts who need consistent Athena-readable tables

## High-level flow

1. source collectors emit raw block, transaction, and event payloads to Kafka
2. ingestion jobs validate and wrap those payloads in a canonical envelope
3. validated payloads are persisted to S3 in time-based partitions
4. Spark jobs compact raw records into bronze tables
5. curated normalization jobs produce silver and gold datasets
6. Glue catalog metadata is refreshed so Athena can query the latest partitions

## Storage layers

- raw: immutable payload retention for replay and auditing
- bronze: compacted records close to source structure
- silver: standardized schemas and normalized dimensions
- gold: analyst-friendly marts and ML-oriented feature tables

## Non-functional priorities

- ingestion throughput must scale with high-volume chains
- schema evolution must be explicit and backwards aware
- orchestration must support replay and backfill without ad hoc scripts
- query patterns should favor partition pruning in Athena

## Local development assumptions

- local runs use an explicit aws profile instead of implicit instance credentials
- S3-compatible local tooling can use path-style addressing when needed
- Glue integration should remain configurable so metadata tests can point at a sandbox catalog
