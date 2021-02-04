# Raw Event Envelope

The ingestion layer wraps every source payload in a canonical envelope before persistence.

## Required fields

- `chain`
- `dataset`
- `source`
- `eventId`
- `eventTimestamp`
- `receivedTimestamp`
- `payload`
- `headers`

This keeps replay and auditing logic independent from chain-specific payload structure.
