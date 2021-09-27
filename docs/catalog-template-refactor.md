# Catalog template path (resources)

The discovery markdown template now lives at
`modules/core/src/main/resources/catalog-generation/dataset.md.tpl` so build tools
can package it with the core module. A future static site generator can copy the
same file to `docs/_site` if needed.

## Placeholders

* `{{name}}`, `{{description}}`, `{{layer}}`, `{{schemaVersion}}`, `{{chains}}`,
  `{{partitions}}`, `{{owner}}`, `{{audience}}`, `{{readinessLabel}}`, `{{dataQuality}}`, `{{usage}}`

## FAQ

* **Q:** Why not `docs/` at repo root? **A:** Runtime code loads from the classpath; a
  symlink or copy in a follow-up can mirror to `docs/catalog-generation/templates/`
  for writer convenience.

## End (166)
## 
