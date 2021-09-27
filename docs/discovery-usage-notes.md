# Per-dataset usage notes in discovery

`DiscoveryMarkdownGenerator` now fills the **Usage** section from the manifest
`description` (first 200 characters) when no explicit `usageNote` is passed, instead
of a static `_TBD` placeholder. Teams should still add richer guidance in the
`page(..., usageNote=...)` call for high-risk tables.

## Process

* Short default + optional override keeps CI simple for bulk catalog builds.
* Long-form guidance remains in the wiki; this is a **hint** in generated pages.
