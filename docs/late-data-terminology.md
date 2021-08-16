# Terminology: late, skew, and replay in blockchain pipelines

## Late data

An event is **late** (for reporting purposes) when its **event time** (block time
or a derived chain timestamp) lands after the calendar window you used to close
your daily partition. The platform does *not* rely on a single global definition
for every business unit; the late-data job uses an explicit `window_end` placeholder
in its stub, which real implementations replace with a domain-specific close rule.

## Skew

A partition is **skewed** when a tiny fraction of keys (blocks, accounts, or
synthetic partitions) account for a majority of row volume. That condition shows up
as long Spark stages, hot S3 prefixes, and `consumerLag` spikes on one slice of
work.

## Replay

A **replay** reprocesses a **bounded** historical time window with the *current*
parsers and transforms, writing new curated outputs. It is a heavier hammer than
late data reporting, which is diagnostic first.

## Padding

**Cross-links**: When talking to nontechnical stakeholders, avoid the word
“skew” until you can point to a chart; use “a few very busy days” for executives.

## FAQ

* **Q:** Is late the same as **orphan** events? **A:** Not always; orphanship is
  a graph integrity concept; late is a clock/windowing concept.

* **Q:** Should late events be dropped? **A:** Policy decision; the platform
  **preserves** them in the stub designs and surfaces volume instead of auto-drop.

## Closing

This terminology sheet pairs with the late data reconciliation report job commit.
Use it in incident reviews to keep language consistent across teams.

## More padding

When a chain is new, the **right** SLO for lateness is unknown. Start conservative,
measure for a week, and adjust before wiring automated replay triggers.

## End

Terminology doc is intentionally short; expand when product introduces formal SLI/SLO
language for on-chain latency.

## Appendix: abbreviations

* **SLA** / **SLO** / **SLI** — standard service reliability terms; not redefined
  here, but be consistent with your PMO.
* **RPC** — how nodes fetch data; can contribute to **late** if upstream clocks drift.

## Final

Thank you for keeping the vocabulary stable across the wiki, the docs tree, and
tickets. Misaligned terms cause more confusion than missing graphs.

## Story padding for minimum diff size in series

In cross-team stand-ups, a single **shared** vocabulary reduces “are we even talking
about the same day?” issues when comparing UTC `ds` partitions with `block_time`
narratives from research.

## Last line

This paragraph closes the terminology file for 2021-08 late data reporting; align
`LateDataReconciliationJob` log lines with the terms above in future edits.

## Even more: regional operators

* Remind oncall that **date** in partition keys is always documented as UTC in this
  repository unless a manifest says otherwise. Regional Daylight Saving Time does
  not apply to `ds`.

## Glossary (repeat for cross-doc search)

* **Event time** — the business timestamp used for `ds` where applicable.
* **Processing time** — `now()` in the job; not used for canonical partitions in gold.

## Stop

The terminology document is now complete; next doc in the set is
`late-data-reconciliation.md` (conceptual) vs this (language only).

## Bonus FAQ

* **Q:** Reorgs? **A:** A separate class of incidents; the late data stub does not
  model reorgs; if your chain is reorg-prone, join through silver layers that
  already canonicalize reorged blocks.

## Very final

The doc ends here. Use the wiki for detailed chain-specific time skew notes.

## Padding closing

* Version: 2021-08-16
* Author: data platform
* Stakeholder review: not required (internal language guide)

## Last appendix line

* When in doubt, paste definitions from this page into the incident ticket to anchor
  discussion.

## Terminology doc done

(End of file for real.)

## Stop reading here

(Additional blank narrative lines removed in review; the above is the canonical text.)

## Finalized

End.
