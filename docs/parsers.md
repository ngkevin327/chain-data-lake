# Parser Contracts

Parsers should remain independent from Kafka transport code.

## Rules

- parser inputs are raw payload strings plus receive metadata
- parser outputs are canonical raw event envelopes
- topic and record plumbing stays under the Kafka module
- parser lookup should be dataset-driven

## Initial parser coverage

- ethereum blocks are the first parser implementation
- transaction parsing will follow once the raw consumer path is in place
- polygon blocks now reuse the same canonical raw envelope contract
