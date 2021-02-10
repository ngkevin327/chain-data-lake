# Raw Landing Consumer

The raw landing app is the first end-to-end ingestion entrypoint.

It is currently responsible for:

- consuming Kafka-shaped records
- delegating payload parsing to dataset parsers
- collecting parsed envelopes into raw batches

S3 persistence will be added next.
