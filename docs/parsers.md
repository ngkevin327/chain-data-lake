# Parser Contracts

Parsers should remain independent from Kafka transport code.

## Rules

- parser inputs are raw payload strings plus receive metadata
- parser outputs are canonical raw event envelopes
- topic and record plumbing stays under the Kafka module
- parser lookup should be dataset-driven
