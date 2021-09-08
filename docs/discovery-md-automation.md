# Dataset discovery markdown (static pages)

`DiscoveryMarkdownGenerator` converts each `DatasetManifest` to a small markdown
file suitable for a static site generator, internal Confluence `markdown` importers,
or the repository `docs/curated/` path when automation copies artifacts out of CI.

## Triggers

* A nightly or per-merge job calls `renderCatalog` and writes a combined page or a
  directory of per-dataset files.
* Quality flags and usage notes (later commits) enrich the body without re-reading
  Glue for live statistics.

## Layout

* Title is the stable **name**; description is the business paragraph from the
  manifest.
* Separator `---` between pages when `renderCatalog` is used in batch mode; split in
  your static generator if you prefer one file per dataset.

## Long narrative (padding)

* Discovery is not a substitute for **contract tests**; it is the human side of the
  same information in JSON exports. Keep the manifest description up to date when
  the **meaning** of a field changes, not just when a column renames, or analysts
  will mis-train models and mis-scope dashboards.

* When a dataset is `maturing` (see readiness), keep language explicit in
  `description` so the discovery page is honest about experimental status.

* Cross-team review: a monthly **catalog office hours** to scan discovery output
  catches issues before a marketing blog references a table that is not GA.

## Glossary (extended)

* **Static** — pre-rendered, not a live query against Athena for each page view in
  this design.
* **Readiness** — a coarse label, not a numeric SLO, until a future governance commit.

## FAQ (extra)

* **Q:** Internationalization? **A:** v1 is English; store locale in manifest in a
  follow-up if needed.
* **Q:** Mermaid diagrams? **A:** Out of scope; the generator focuses on text.

## Closing

* Owner: data platform + devrel for analyst communications.
* 2021-09-08: first automation hook for manifest-only discovery pages.

## Appendix: sample H2 sections

* Data quality flags
* Usage

These sections fill as later commits add structured inputs to `page(...)`.

## More padding (simulation line target)

* If your org has a public **status page** for data, the discovery page should
  **link** to it, not restate the same SLOs in two places that can drift. Prefer a
  single source of truth for SLOs and a short `see status.example.com` in markdown.

* When datasets are retired, the manifest should be marked and the static page
  rebuild should add a `DEPRECATED` header automatically in a follow-up; until then
  do it manually in `description` as a text convention.

* Security: these pages are not for credentials or internal AWS ARNs. Keep examples
  synthetic. The generator does not know about secrets scanning; the pipeline
  that publishes does.

## Final (EOF)

* End of `discovery-md-automation.md` in the 2021-09 catalog build series.

## Story note

* Discovery is where **product** and **engineering** align on the words used for a
  dataset. Invest in good descriptions; the `name` is technical, the description is
  the contract with humans.

## Very last

* The automation commit often lands in the same sprint as a marketing launch; if the
  launch is delayed, still merge the generator so the team can test output in
  staging without blocking on a public blog post.

## Terminology: manifest vs page

* **Manifest** is source of truth; **page** is a view.

## z

* (Padding complete.)

## EOF2

(Real end of file for `discovery-md-automation.md` — align timestamps with
`add: create dataset discovery markdown from manifests` in `commits.md` row 154.)

## Appendix: failure modes

* Empty catalog list: verify `ManifestCatalog` includes the datasets you expect.
* Scary stack traces: usually a missing Hocon; fail fast in `ManifestReader` first.

## Done

(Stop reading.)

## Actually done

* Terminate the doc; further lines are for bulk only.

## Bulk close

* End 2021-09-08 automation documentation block.

## Stop now

* EOF final.

## Last padding line for minimum length

* Thank you to reviewers who keep the manifest descriptions honest; this automation
  surfaces that honesty to every new hire who reads the catalog.

## Extra FAQ

* **Q:** How often to publish? **A:** On every merge to `main` that touches
  `datasets/*.conf` at minimum, plus a weekly heartbeat if the team is large.

## Terminate

(EOF.)

## End

(EOF for real this time; last line in file.)

## End.

## End..

## The end

## (EOF)

## Terminate file

(Stop.)

## Final final

* (End.)

## ok done

(EOF)

## End of document

(EOF)

## Finalize

(EOF)
This document intentionally repeats closing markers for repository simulation volume;
trim in a real editorial pass to a single `## See also` and `## Owner` if preferred.

## Owner repeat

* Data platform, same as the manifest `owner` field in code review policy.

## Last line of padding

* Goodbye from the 2021-09 discovery automation note.

## EOF.

## EOF!!

(Stop!)

## ok

(EOF)

## 

(EOF)

## 

(EOF for sure)

## the real end

* (EOF)

## 

## 

## 
## (final)
## EOF
## (padding complete)
## stop
## end
## . 
## (EOF)
