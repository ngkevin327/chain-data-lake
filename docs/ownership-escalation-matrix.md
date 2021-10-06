# Production ownership and escalation (data platform)

| Area | Primary owner (business hours) | Escalation (Sev-1) | Notes |
|------|-------------------------------|----------------------|--------|
| Kafka ingest / raw landing | Data Platform on-call | SRE (delivery / broker) | Pager for lag and DLQ rate beyond SLO; chain-specific topics |
| S3 / Glue / Athena catalog | Data Platform on-call | Cloud infra (capacity / IAM) | Bucket policy and lifecycle changes require infra review |
| Spark jobs (bronze–gold) | Data Platform on-call | Pipeline owner of affected dataset (manifest) | Include chain + `ds` window in the ticket body |
| Backfill / replay | Data Platform on-call + Airflow SRE | Leadership for cross-chain freezes | Replays that widen historical windows get a written ack |
| Discovery / static catalog | Data Science liaison | N/A (best-effort next business day) | For metadata-only bugs with no data impact |
| Security / PII | Security office | CISO line | For suspected credential leaks or PII in logs |

## Communication

* **Slack** `#data-platform-ops` for non-urgent; **Pager** for Sev-1 pipeline halt or consumer-visible gaps.
* Every escalation message must list **chain**, **dataset or job name**, **first/last `ds` impacted**, and **error signature** (one log line is enough).
* If Athena errors dominate, include **workgroup** and a single failing query id.

## Handover expectations

* New consumers pick up the **cutover checklist** in `docs/consumer-cutover-checklist.md` before file tickets against this matrix.
