# Blockchain Data Platform

Initial repository scaffold for a blockchain ingestion and processing platform.

## Planned modules

- `modules/core`: shared models, configuration, and cloud helpers
- `modules/ingestion`: Kafka consumers and raw data landing jobs
- `modules/processing`: Spark jobs for bronze, silver, and gold datasets

## Architecture direction

The platform is intended to:

1. ingest normalized blockchain payloads from Kafka
2. persist raw events to S3 using partitioned storage layouts
3. transform raw events into curated datasets with Spark
4. register curated datasets in AWS Glue for Athena access

## Repository status

This commit bootstraps the repository layout and base build.
