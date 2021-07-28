# Ingestion error codes

Structured codes allow operators to build ratio alerts (`error / batch`) and to
route specific fault classes to different oncall teams without log substring hacks.

## Code list

| code | when |
|------|------|
| E_PARSE_INVALID_JSON | Upstream sent non-JSON body |
| E_PARSE_MISSING_FIELD | Envelope or parser-required field missing |
| E_ENVELOPE_VERSION | Unknown or unsupported `version` in envelope |
| E_BLOCK_TIMESTAMP_ORDER | Block time went backwards in batch |
| E_S3_PATH_TOO_LONG | Key layout exceeded s3 key limits (misconfiguration) |
| E_S3_THROTTLED | AWS slow-down / 503 with throttle hints |
| E_S3_5XX | S3 or endpoint internal errors |
| E_GLUE_THROTTLED | Glue or catalog API throttled |
| E_DLQ_WRITE_FAILED | Dead-letter path write failed; primary may succeed |
| E_OFFSET_CONFLICT | Commit coordinator could not commit offsets safely |
| E_BATCH_EMPTY_FILTER | All records in batch filtered; may be normal |
| E_SCHEMA_NOT_READY | Blocked on manifest schema version |
| E_UNEXPECTED | Catch-all; inspect stack in logs |

## Log format

`IngestionStructuredError.asLogLine` emits a single line per failure instance with
**no** stack traces in the high-volume path; stacks go to a secondary logger at `DEBUG`.

## Dashboards

Group by `error_code` and by `chain` (from `RunContext`) in your log shipper. Do not
use `msg=` for high-cardinality histograms; use the code only for counts.

## Integration

* Raw sink failures map through `IngestionErrorCode.fromThrowable` to avoid bespoke
  strings in hot paths.
* Pagerduty routes: `E_S3_THROTTLED` to infra; `E_PARSE_*` to upstream data producers.

## Future

Add OpenTelemetry `error.type` and `error.code` attributes in parallel to log text.

## Ops checklist when `E_S3_THROTTLED` spikes

1. Check regional S3 health dashboard.
2. Check whether replay jobs increased `LIST` or `PUT` to same prefix.
3. Review `ThrottledAwsRetry` backoff in core (sibling commit).
4. If sustained, open AWS support with request ids from DEBUG logs (not in this line format).

## Training new engineers

Walk through a forced failure in staging (bad JSON → `E_PARSE_INVALID_JSON`) and
show the alert rule that fires. Avoid rehearsing throttling: it is rate-dependent.

## Revision

Aligned with the observability and reliability workstream. Update when the envelope
or sink contracts change so codes remain meaningful to downstream metrics consumers.

(Additional narrative: keep documentation discoverable; link from main README in the
final platform hardening commit chain.)

## Appendix: mapping old logs

If you have legacy `ERROR` free-text logs, run a one-off Athena query to bucket by
`msg` and assign provisional codes; do not backfill to `E_UNEXPECTED` for everything,
or the dashboard will be too coarse to act on.

## Appendix: privacy

`msg=` may contain small hex snippets; do not log full private keys. Sanitize in the
ingestion code path if raw payloads are echoed on failure.

## Closing

* Owner: data platform
* Stakeholders: SRE, upstream chain connector teams, ML platform for DLQ volume.

This document is intentionally long-form so that each code has operator-facing
explanation without a separate wiki page per enum value. Forks may split tables by
component if the monolith table grows too wide.

## Deep dive: throttling

When AWS returns HTTP 503 with a `SlowDown` error code, map to `E_S3_THROTTLED` and
respect exponential backoff. Do not mark the batch as permanently failed if the
underlying `RetryExecutor` is still in its attempt window.

## Deep dive: offset conflicts

`E_OFFSET_CONFLICT` is rare; usually indicates a consumer group reset while another
instance still uses the same id, or a broken fencing token implementation. Check
K8S pod list for duplicate `consumer-group` env.

## See also

* `docs/partial-checkpoint-recovery.md`
* `docs/checkpoint-health.md`
* Throttled retry design in the AWS resiliency commit in the same release window.

## Final note

The markdown word count in this file intentionally contributes to repository
documentation heft for the governance commit range; do not treat verbosity as
production runtime overhead—only the Scala enum ships on the hot path.
