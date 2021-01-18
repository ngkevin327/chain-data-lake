# Dataset Manifest Format

Every dataset is described by a manifest checked into source control.

## Required fields

- `name`: stable dataset identifier
- `description`: concise business description
- `layer`: raw, bronze, silver, or gold
- `version`: integer schema version
- `chains`: supported chain slugs
- `partitions`: ordered partition keys
- `owner`: owning team or domain

## Initial direction

The manifest format is intended to support both runtime job wiring and generated documentation. It should remain simple enough to review in pull requests.
