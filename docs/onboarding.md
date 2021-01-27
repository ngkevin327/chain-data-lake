# Onboarding Notes

## AWS access

- set a named local aws profile with access to the sandbox S3 buckets
- confirm the configured Glue database exists or update `platform.aws.glue-database`
- use `PLATFORM_ENV=local` when running jobs from a workstation

## Kafka access

- make sure local topic aliases point to the intended sandbox cluster
- keep consumer groups scoped to a local or personal prefix when testing
- disable auto commit so replay and retry behavior matches production

## Local expectations

- ingestion code should favor explicit config over implicit machine state
- Spark defaults are intentionally small for local execution
- dataset manifests under `modules/core/src/main/resources/datasets` are the source of truth for dataset metadata used by the data platform pipeline
