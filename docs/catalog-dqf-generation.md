# Data quality flags in generated discovery

`DiscoveryMarkdownGenerator` now **merges** caller-supplied `qualityFlags` with
`defaultDataQuality` when the map is empty, so every page lists freshness, null rate,
and duplicate pointers even before live metrics are wired in.

## Intent

* Downstream readers see a **stable** set of section headers; values may be
  placeholder text until monitoring lands per dataset.

## Related

* `curated-null-rate-reports.md` for the null leg of the story.
* `athena-discovery-validation-cost.md` for cheap validation queries.

## End (2021-09-22 164)
## 
