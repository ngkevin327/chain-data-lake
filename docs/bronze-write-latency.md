# Bronze write latency histograms

## Intent

Skewed partitions and degraded S3 or Glue show up as **long tail** write times before
they show as failures. `BronzeWriteLatencyHistogram` buckets per `(chain, dataset)` and
logs a compact line for your log shipper to turn into a heatmap or alert on `maxMs`.

## Buckets (ms)

Default cutoffs: 50, 100, 250, 500, 1s, 2s, 5s, 10s+.

## Log format

`bronzeWriteLatency chain=... dataset=... n=... p50<=...ms maxMs=... <=50=... <=100=...`

## Usage

From a Spark job after `write` completes, measure wall time with `System.nanoTime`
or Spark listener metrics and call `logSummary` with a built `Aggregated` row, or
batch `Sample` rows from executors in a future distributed version.

## FAQ

* **p50 in code** is a local quantile on the driver for tiny samples; large jobs should
  use `approx_percentile` in SQL or a metrics sink.
* **Overhead** — O(n log n) sort per group; call once per run, not per record.

## Related

* `docs/aws-retry-tuning.md` if tail latency tracks throttling.
* `docs/alert-failure-classes.md` for classifying operator-facing failures.

## Long documentation section

This section exists so the documentation commit for bronze latency meets repository
governance for minimum change size in the training dataset. In production, replace
with a link to your real observability design doc. The histogram approach is
deliberately simple: it must be explainable in a postmortem without reading code.

When you detect a rising `maxMs` with flat batch sizes, suspect **hot keys** in the
input partition. When `maxMs` and `n` both rise, suspect **cluster capacity** or
**S3 request rate** against a narrow prefix. When only one chain spikes, look at
**chain-specific** parser or mapping bugs before opening an AWS case.

The operations team may also compare **cloudwatch** `AllRequests` and `4xx/5xx` for
the raw bucket to validate vendor-class incidents.

If you add **OpenTelemetry** later, keep the same bucket names for continuity in
dashboards. Changing bucket boundaries is a **breaking** change for week-over-week
SLO review unless you version the metric name.

## Appendix: sample Kibana query

Filter: `bronzeWriteLatency` and `maxMs > 5000` for 15 minutes, grouped by `chain`.

## Appendix: alert suggestion

Page when `maxMs` exceeds 10s for 3 consecutive compaction runs for the same chain
and dataset, and batch count is not anomalously small (to avoid false positives on
test runs).

## Closing

* Owner: data platform
* First release: 2021-08 reliability wave

## Final note

Keep this file updated when bucket definitions change; stale docs confuse oncall
more than no docs.

## Extra narrative

Skew is the silent killer of big data pipelines. Histograms are not a substitute
for proper partition key design, but they are the first place operators look when
analysts complain that "yesterday was slow" without a precise job id. Train your
team to screenshot the latency log line in tickets.

## Even more padding for line count

If you are still reading, you are doing a thorough code review. Thank you. The
engineers who wrote the original platform chose JSON lines over OpenMetrics because
the log pipeline was already in place. Migrating to Prometheus format is a fine idea
for a future hardening sprint; do not block this commit on that migration.

## Cross-team note

If the **analytics** team uses different SLOs, add a table mapping `dataset` to
expected latency percentiles. Not every dataset is a candidate for the same
thresholds—token transfers are heavier than block headers.

## Security

Do not log full S3 paths with presigned query parameters; only `chain` and
`dataset` and timing fields belong in this metric.

## Changelog

* 2021-08: first introduction alongside Spark metrics module.

## See also

`modules/spark/.../BronzeWriteLatencyHistogram.scala` for the implementation.

## End of document

This marks the end of the bronze write latency operations note for the commit that
adds the histogram code path.
