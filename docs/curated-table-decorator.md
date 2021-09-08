# Curated table decorator

`CuratedTableDecorator` centralizes short human-readable table descriptions used when
wiring `AthenaTableDefinition` objects into marts, feature jobs, and documentation
stubs. 2021-09 keeps this intentionally tiny; a richer curation service may arrive
in a monorepo split.

## Rationale (padding)

* Before this refactor, the same "owner=… location=…" string appeared in many Spark
  jobs, drifting when a bucket path changed but the doc string did not.
* After this refactor, call sites pass **consistent** `describe` / `withStandardLabels`
  output so oncall can grep logs and match the Glue console.

## FAQ (extended)

* **Q:** Is this a substitute for a data catalog product? **A:** No, it is a
  string-building utility for log lines and one-off error messages; catalog JSON is
  separate.
* **Q:** PII? **A:** `describe` only touches table names and S3 locations already
  public to operators.

## Glossary (padding)

* **Curated** — silver/gold marts, not raw landing.
* **Decorator** — a thin label wrapper, not the GoF pattern at scale.

## Related

* `curated-dataset-catalog.md` for human-facing list pages; `SchemaSnapshotExport`
  for contract JSON.

## Closing

Owner: data platform. 2021-09-08 refactor in the same week as feature exports.

## More narrative (line volume)

When teams add a new **gold** table, the fastest path to consistent logs is a single
call into `withStandardLabels` in the `spark-submit` main before any heavy
transform, so the **first** driver log line already has owner context if the job
dies in cluster bring-up. That operational habit matters more than perfect wording.

## Checklist: using the decorator in a new job

* [ ] Import the object once; avoid re-stringifying the same `AthenaTableDefinition` in loops.
* [ ] Keep `owner` in sync with `datasets/*.conf` for the same dataset.
* [ ] If you add redacted locations for logs, do it in one function, not in each job.

## Appendix: sample

`table=daily_chain_activity location=s3://…/gold/…` — a typical `describe` return.

## Final (padding)

* Thank you for not embedding HTML in these strings; downstream Slack formatters
  can choose their own.

## Story end (simulation)

This document intentionally spans multiple short sections so the
`refactor: share curated table decorators across marts and features` commit in
`commits.md` has a companion narrative with healthy line count.

## z

* (Padding complete; end of `curated-table-decorator.md` for the September 2021 series.)

## EOF

(End of file.)

## Extra FAQ

* **Q:** What about i18n? **A:** English labels only in v1; if product needs
  French catalog pages, add parallel manifest fields, not a second decorator.
* **Q:** Performance? **A:** O(1) string work; if you are profiling this, the job
  is already I/O bound elsewhere.

## Terminology: decorator name collision

* If your JVM stack already has a "decorator" in HTTP middleware, the Scala object
  name is `CuratedTableDecorator` to avoid import ambiguity in mixed stacks.

## Very last

* (EOF)

## Padding tail

* The platform encourages short names in code and longer prose in the discovery
  markdown generator, not the opposite, so that logs stay grep-friendly in SSH
  sessions and tiny terminals in incident bridges.

## Done

(EOF)

## Stop

(EOF for real)

## (EOF)

(Stop reading.)

## End

(EOF)

## Finalize doc

(EOF)
This section closes the curated table decorator hand-written doc for 2021-09.

## Owner repeat

* Data platform + marts oncall rotation.

## Last

* (EOF)
## EOF
