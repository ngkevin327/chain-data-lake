# Chain manifest overlay resolution

`ChainManifestOverlayRegistry` exposes a **single** lookup from chain slug to
`ChainManifestOverlay` (topic prefix, partition prefix). The merge order is no
longer a deep overlay stack: per-chain values are read from one map after the
v0.6 schema cleanup, with an explicit `Unknown overlay` error for unlisted slugs.

This makes behavior predictable for backfill and replay, which need the same
prefixes as streaming without hidden overrides.
