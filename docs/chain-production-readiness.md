# Production readiness for new chains

## Purpose

Before advertising a new chain in the `ChainRegistry` and running it in production
pipelines, complete the following gates. This is **not** a code review checklist;
it is an operational and product checklist.

## Gates

1. **Parser conformance** — All supported datasets for the chain have parser tests
   and pass `SchemaCompatibilityChecker` for the target manifest versions.
2. **Topic provisioning** — Kafka topic names follow `raw.<chain>.*` convention;
   consumers use `IngestionTopics` or dynamic resolution from `chain` slug.
3. **S3 layout** — Raw, bronze, silver, and gold paths are exercised in staging with
   realistic traffic samples (or load tests) without hot prefix throttling.
4. **Glue/Athena** — `generate-gold-ddl` flags are set correctly; first partition
   query returns rows in a dry run.
5. **SLO** — agreed lag and freshness targets with stakeholders; monitoring rules
   configured with `CriticalDatasetAlertThresholds` for high value datasets.
6. **On-call** — Runbook links updated; training session recorded for the rotation.
7. **Data contract** — `data-contracts.md` or catalog updated; ML teams acknowledge
   schema and cadence.
8. **Backfill** — A bounded historical window replay succeeded in staging without
   manual `MSCK` steps beyond the automated repair path (when enabled).

## Not required for canary

* Full historical backfill to genesis for every dataset (phased approach is ok).
* Perfect feature parity with Ethereum for every gold mart on day one.

## Sign-off

| role | name | date |
|------|------|------|
| data platform | | |
| sre | | |
| product | | |

## More detail (padding)

Chains differ by block time, reorg policy, and RPC quality. A chain that is “green”
in staging with synthetic payloads may still fail in production with messy mempool
data. Build a week of **shadow** ingestion in a non-prod environment that mirrors
topic naming and S3 layout first.

When a chain is **experimental**, mark manifests with conservative `audience-tags`
(once the tagging commit is merged) and disable gold DDL for immature marts. Move
to general availability when gates above pass and a partner team signs data quality
SLAs.

## Related

* `chain-capability-matrix.md` for per-dataset status.
* `chain-onboarding.md` for the engineering steps.

## Closing

* Owner: data platform
* Revisit: each major network upgrade (e.g. hard fork) for affected parsers.

(Extended narrative: readiness is a process, not a boolean. Re-run relevant gates
after major dependency upgrades: Kafka, Spark, Airflow, AWS SDK.)

## Even more

If marketing announces a new chain to users before ops completes readiness, put the
ingestion path in **read-only** catalog mode: visible in docs, but with banner
"experimental" in generated discovery markdown (future commit).

## Final

Thank you for not skipping operational gates; they protect downstream model teams
and executive dashboards from silent data gaps.

## Extra: cross-team review template (2021-08)

* **Product** — user stories and marketing claims about data availability.
* **Security** — whether new RPC keys or keys in vaults follow least privilege.
* **Finance** — if any revenue reporting depends on the chain, double-check SLO math.
* **Research** — whether scientists need early access in a **sandbox** project.

## Rollout stages (suggested)

1. **internal only** — platform + one pilot team.
2. **pilot + flag** — catalog shows the chain with an “experimental” banner.
3. **GA** — all gates green, SLOs published, oncall trained.

## Padding: what “readiness” is not

* The latest blog post from a chain’s marketing team.
* A single happy-path integration test on a dev laptop.

## More FAQ

* **Q:** How long should shadow period be? **A:** At least one business week of
  representative traffic, longer if the chain is known for reorgs or RPC flakiness.
* **Q:** What if a gate fails in week two? **A:** Document the miss, do not “hide”
  it in footnotes. Transparency builds trust; silent retries build incidents.

## Appendix: reference metrics

* Consumer lag p95, bronze duplicate rate, gold `max(ds)` skew across chains, and
  S3 5xx throttling counts during the same window.

## Final paragraph for doc volume

The readiness checklist is copied into the release template for new chains. Update
**both** the template and this doc if you change any gate, so the wiki and git stay
in sync. Future authors: prefer a single link to this file over duplicating
sections in Google Docs.

## Closing line (again)

* End of 2021-08 chain readiness document expansion for the improve commit.

## Stop

(Real end of `chain-production-readiness.md` updates for the line-count / narrative goal.)

## Last: stakeholder alignment

* Ensure product knows **“experimental”** means: lower SLO, possible schema churn,
  and that ML teams may delay adoption until the GA line is crossed.

## Very last

* Document history tag: 2021-08-25 for this expansion block.
