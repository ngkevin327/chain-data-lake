# Data Platform Blockchain Pipeline

This repository hosts a data pipeline used to ingest blockchain activity, store raw history, and build curated analytical datasets for internal analytics and ML workflows.

## Planned modules

- `modules/core`: shared models, configuration, cloud helpers, and manifest loading
- `modules/ingestion`: Kafka consumers, event parsing, raw S3 sinks, and operational summaries
- `modules/spark`: Spark jobs for bronze, silver, and gold datasets

## Architecture direction

The initial architecture is centered on a mixed streaming and batch design:

1. blockchain collectors publish normalized event envelopes into Kafka topics
2. ingestion services consume Kafka batches and land raw partitions to S3
3. Spark jobs compact raw payloads into bronze datasets and build curated silver and gold tables
4. AWS Glue maintains schemas and partitions for Athena consumers
5. Airflow orchestrates health checks, transforms, backfills, and quality gates

## Design goals

- support multiple chains and dataset families without hard-coded branching
- keep raw payload fidelity high enough for replay and reprocessing
- make partitioning and storage conventions explicit from the beginning
- expose dataset contracts clearly for analytics and ML teams

## Repository status

The codebase is in the bootstrap phase. Core build structure exists, while ingestion, Spark processing, and metadata modules will be implemented incrementally.

## Early job entrypoints

- `BronzeJob`: intended to compact raw landed payloads into bronze datasets
- `SilverJob`: intended to normalize bronze outputs into curated tables

## Ingestion status

The repository now includes a canonical raw event envelope and the first ethereum block parser.

## Query validation

Sample Athena-oriented query fixtures live under `docs/sample-queries`.
