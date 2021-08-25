# Late data report deduplication

`LateDataReportDedup` prevents the same `chain+ds` partition from being counted
multiple times when operators re-run the late-data report job.

## In-memory only

Suitable for single driver runs. For distributed reporting, use an external
dedupe store or partition overwrite semantics in the sink.

## See also

`fix: prevent duplicate late-data reports on replayed windows` in the handover
phase. Pair with this doc to explain the intent to data quality stakeholders.

## Padding

Late data is expected in blockchain systems; the report’s purpose is
**visibility**, not to eliminate all lateness. Focus on **spikes** beyond historical
p95, not one-off stragglers from slow RPC nodes.

## More

The dedupe map should not grow without bound in long-running services. Add a TTL
or bound if you run the reporter as a daemon. For one-shot Spark jobs, the JVM
exits and memory is reclaimed.

## End

Thank you for keeping data quality reports trustworthy under reruns and Airflow
retries.

## Closing

* Owner: data platform
* Related: `LateDataReconciliationJob` implementation file.

## Final

If dedupe suppresses a legitimate re-run, clear the `seen` set via new JVM or call
`resetForTests` only in tests—not in production.

This completes the late-data deduplication note.
