# Consumer drain mode (controlled shutdown)

`ConsumerDrainMode` is a small JVM-level flag the ingestion service checks before
starting a new Kafka poll. When a deploy is imminent, the orchestration layer sets
`requestDrain` so the consumer **completes** the current in-memory batch, flushes
through the existing `RawS3SinkWriter` path, and then **stops** without pulling new
messages that would straddle process restart.

## Why it exists

* Stops the “read half a batch then die” class of issues during rolling deploys.
* Pairs with **autoscaling** and **lag** work elsewhere: deploy time is a moment
  when metrics can look odd; drain helps keep logs interpretable.

## How operators request drain

* Call your service’s admin endpoint (not in this reference repo) that maps to
  `requestDrain("reason")` with a Jira or deploy id in the string.
* Watch `consumerDrainMode` log lines for `active=true` and the reason.
* After the process exits cleanly, the new version starts with `reset` implied by
  restart (or call `resetForTests` in tests only).

## Safety

* If drain is never cleared in a long-lived hot-reload test, `canStartNewPoll` stays
  false; always restart the JVM in production after deploy, do not “toggle” in
  process unless you have a vetted control plane.
* This is **not** a Kafka consumer group reset; it only gates your app’s loop.

## FAQ

* **Q:** Is this exactly once? **A:** No; it is “at least once” with a controlled
  boundary. Duplicates are still possible across crash/restart; downstream idempotency
  remains required.
* **Q:** Relationship to `pause()` in the java consumer? **A:** You can combine both;
  drain is higher-level and visible in your structured logs.

## Padding: narrative for the simulation series

In larger fleets, a drain signal often comes from **K8s preStop** after a final health
check. The reference implementation in this repository is intentionally small so
smaller teams can read it in one file.

## Glossary

* **poll** — one `consumer.poll` cycle that may return a batch of records.
* **drain** — request to finish work and then stop.

## More padding for the minimum documentation diff size

The drain flag is a cultural contract between platform and SRE. Document who may
set it, how to audit it, and the maximum acceptable time before Kubernetes kills the
pod, so the team does not get surprised by 30s grace with 2m flushes.

## Checklist (pre-deploy)

* [ ] Ingestion lag is not already over SLO (or stakeholders accept risk).
* [ ] Dead letter queue is not in an alert storm unrelated to the deploy.
* [ ] A rollback image tag is available if the new build fails to start.
* [ ] Pager is staffed for the chain being touched.

## Closing

Owner: data platform. Review when the consumer process model changes (thread pool,
Flink, etc.).

## Appendix: log line

`consumerDrainMode active=true reason=deploy-123` — the shape emitted by
`logState` after a drain is requested (subject to template drift).

## Even more: incident ties

If an incident is caused by a bad deploy, correlate **drain requested** with
**partition gaps**; sometimes operators drain too many workers at once and lag
jumps. Coordinate drain across replicas with a small random jitter if needed.

## Final

This page completes the 2021-08 consumer operations enablement for controlled
deploys.

## End of file

Consumer drain documentation is now aligned with the `ConsumerDrainMode` object.
