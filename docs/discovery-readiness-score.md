# Readiness score in generated catalog

Curated (gold) datasets published for analysts get a **readiness score** on the
generated page (template + inline path): **80** for gold+analyst, **60** for
other gold, **40** for non-gold. The score is derived from `layer` and
`audienceTags`; it is not persisted in the manifest and can be used to sort or
triage in CI reports.

## Reference

* See `DiscoveryMarkdownGenerator.readinessScore` for the current mapping.
