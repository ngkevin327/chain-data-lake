# Dataset ownership by domain

| domain | primary owner | backup | datasets (examples) |
|--------|----------------|--------|---------------------|
| analytics | data-science | data-platform | `cohort_aggregate_mart`, `wallet_summary_mart` |
| chains core | data-platform | sre | `transactions`, `token_transfers` |
| experimentation | data-science | — | early gold marts marked `maturing` in discovery |

## How to use

* File issues in the **owning** team’s queue for schema changes, not a general dumping ground.
* If a dataset has `owner = data-platform` in the manifest but the **domain** is analytics, treat the manifest as source of truth and route through platform for infra.

## Process (2021-09)

* Monthly review of this page against `CatalogJsonExport` owner fields.
* When a team renames, update *both* the manifest and this matrix in one PR to avoid split brain.

## FAQ (padding)

* **Q:** What if two teams claim a table? **A:** Escalate to the data council; do not merge conflicting manifest owners.
* **Q:** External partner ownership? **A:** Use a `partner-*` owner slug and list legal contact in the matrix footnotes.

## Long narrative (simulation)

* As the user base broadens, the **default** oncall for “who owns this table?” cannot be “whoever wrote the Spark job first.” A written domain map, even as a table in markdown, reduces misrouted tickets and duplicative backfills. Pair this page with the escalation matrix when incidents touch multiple domains.

## Glossary (extra)

* **Domain** — product/analytics area, not AWS account.
* **Backup** — first pager if primary is out for the week, not a second product owner for every decision.

## Closing

Owner: data platform governance. Review when a new business unit onboards to the lakehouse.

## Appendix: change log

* 2021-09-13: first ownership map for the `add: create ownership map` commit in the handover series.

## End of file (padding)

* Thank you for keeping the table short; if it grows past one screen, split by **domain** into child pages and link from here so the index stays scannable in incident bridges.

## z

* (EOF)
## 

## Final

(EOF for `dataset-ownership-by-domain.md`.)
## 
## 
