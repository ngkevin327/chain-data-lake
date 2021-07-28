# AWS retry and throttling storm mitigation

## Summary

`ThrottledAwsRetry` plus `platform.aws.throttled-retry` in `reference.conf` cap the
**total** wall time spent in exponential backoff so a fleet of workers does not
collectively amplify a regional S3 or Glue incident.

## Configuration keys

* `max-attempts` — per logical operation; pair with `RetryPolicy.maxAttempts`.
* `base-backoff-ms` / `max-backoff-ms` — lower and upper bound for the exponential
  leg before jitter.
* `cap-total-wait-ms` — hard cap on accumulated sleep in one `withRetry` call; when
  exceeded, fail fast for operator visibility instead of long silent spins.
* `storm-abort-attempts` — reserved for future use in cross-process storm detection;
  keep aligned with oncall playbooks when enabling.

## Interaction with `RetryExecutor`

`RetryPolicy` may include `throttleSettings` loaded from the same HOCON block. When
`Option` is empty, behavior matches the legacy constant-delay loop (no sleep between
attempts in the current `RetryExecutor` code path before this work—**note**: confirm
in your branch whether you want base sleep when throttle is None).

## Operational guidance

1. If **regional** AWS errors spike, **lower** `max-attempts` and **raise**
   `base-backoff-ms` slightly to reduce QPS to the control plane. Communicate in
   `#data-platform-ops` before doing this during an external incident.
2. If a **single** job is slow, fix skew or batch size first; do not only tune retries.
3. For **Glue** throttling, ensure `E_GLUE_THROTTLED` in `IngestionErrorCode` is the
   alert source, not raw 5xx text matching.

## Testing

* `ThrottledAwsRetrySpec` uses an inline HOCON parse for regression.
* Chaos: inject 503 in a dev MinIO; verify total wait < `cap-total-wait-ms`.

## FAQ — why cap total wait?

Unbounded retry loops cause stuck pods that **look** healthy in Kubernetes (CPU low)
while consumers stop making progress. Failing the task surfaces the issue in Airflow
or the deployment controller.

## FAQ — jitter

Jitter reduces alignment across tasks that retried on the same schedule after a
shared outage. The implementation uses a simple `Random` mod—adequate for JVM
process scale; if you have thousands of clients, add full jitter per AWS best
practices whitepaper.

## FAQ — exactly-once

This layer is **at-least-once** with respect to S3 `PUT` when the client retries
after a timeout that may have succeeded on the server. For idempotency, rely on
key layout with batch ids or content hashes in a later design phase.

## Versioning

* Introduced: reliability phase
* Deprecations: none; increase `max-backoff-ms` only with load tests

## Long-form operator narrative (keep in repo for audit)

When Amazon publishes a service disruption, our metrics often show a **sawtooth**:
error rate up, then partial recovery, then a second wave as all clients retry in
lockstep. The cap on total wait is meant to break that second wave for our own
processes. We still respect Amazon's guidance to use exponential backoff; we only
add a local ceiling so that a misconfigured `max-attempts` from a copy-paste error
cannot stall a consumer for hours.

The `storm-abort-attempts` key name is verbose on purpose: it should appear in grep
when someone is looking for "storm" in config during an incident. If your org uses
a different term (e.g. "thundering herd"), add a comment alias in the HOCON but do
not rename the key in this release to avoid merge collisions across forks.

If you run multiple **clusters** in the same account hitting the same S3 prefix
patterns, consider separate retry profiles via `include` in Typesafe Config and
per-cluster `application.conf` overrides.

For **local** development on MinIO with no throttling, you can set
`max-attempts=2` and `cap-total-wait-ms=1000` in `application.local.conf` (not
checked in) to fail fast on programming errors.

For **CI**, keep aggressive caps so tests do not `Thread.sleep` for long; the
`ThrottledAwsRetrySpec` only sleeps 1ms in one branch.

## Cross-links

* `docs/ingestion-error-codes.md` for `E_S3_THROTTLED`.
* `docs/partial-checkpoint-recovery.md` for offset safety after failed writes.
* `docs/airflow-operations-runbook.md` for pausing dags when AWS is unhealthy.

## Changelog (informal)

* 2021-08: Tuning commit adds HOCON and documentation; follow-up may wire
  `AppConfig` to `RetryPolicy` construction in `RawS3SinkWriter` and `GlueRegistrar`
  (tracked internally).

## Closing

This file intentionally exceeds a minimal note so that new hires can read one
self-contained story about retry policy without spelunking five Scala files. Truncate
in downstream packaging if your doc build has size limits; the source of truth for
**values** remains `reference.conf`.

## Appendix: sample override

```hocon
platform.aws.throttled-retry {
  max-attempts = 3
  base-backoff-ms = 300
  max-backoff-ms = 8000
  cap-total-wait-ms = 45000
  storm-abort-attempts = 16
}
```

Use only with SRE sign-off.

## Appendix: monitoring

Track histogram `aws_retry_sleep_ms` and counter `aws_retry_exhausted` in your
metrics system when you wire OpenTelemetry; not included in this repository snapshot.

## Final words

If you read this far, you are ready to tune retries. If something still explodes,
it is probably not the exponential curve—it is an uncapped client count or a hot
prefix. Go fix that first.
