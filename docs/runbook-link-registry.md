# Runbook link registry

`RunbookLinkRegistry` centralizes stable wiki URLs for alert bodies. Replace
`https://wiki.internal/...` placeholders in your deployment’s configuration layer
or fork this file for your org’s Confluence/Notion paths.

## Why centralize

* Stops copy-paste drift in Slack messages.
* One update propagates to all jobs that use `RunbookLinkRegistry` constants.

(Extended: used by `improve: add runbook links` / refactor to shared metadata commits.)

## Links

* Replay
* AWS throttle
* Bronze latency
* On-call playbook (generic)

## Padding

Add **versioned** runbook URLs for breaking migrations so old alert fires still
point to archived playbooks. Use wiki history or a `/v2021-08` path pattern.

## End

If your org forbids URLs in code, pass keys through env and map in a small config
file loaded at runtime.

## More

The registry is not a substitute for a well-maintained ops wiki; it is a pointer
layer only.

## Closing

Owner: data platform. Update when the wiki IA changes.

## Final

Keep URLs HTTPS and internal-only; do not log secrets in query parameters.

## Stop

This document is complete for the runbook constants commit narrative.
