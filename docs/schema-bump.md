# schema bump and deprecation

1. Update the integer `version` in the dataset manifest when you change any contract
   that affects consumers (column names, nullability, or partition keys).
2. Set `schema-version` to a new semantic string (e.g. `1.1.0`) and run
   `SchemaCompatibilityChecker` against the previous published manifest in CI.
3. For silver rewrites, use `SilverSchemaMigrationHelper` to map old column names
   to new ones and land a one-off backfill window.
4. After release, append a line to the manifest history file so operators can
   audit the transition.

Deprecated fields are removed only after a release that marked them optional and
notified consumers via the curated catalog and Glue table properties.
