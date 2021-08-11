# Alert body renderer

`AlertBodyRenderer` produces Slack, PagerDuty, and email bodies from a shared list
of fact strings. Keep failure detectors free of HTML or markdown so tests stay stable.

## Formatting rules

* Slack: use `*title*` and bullet lines; keep under 3k characters.
* PagerDuty: `summary` only; put details in custom details via integration layer.
* Email: plain text; no embedded images in v1.

(Extended: pair with `airflow_failure_classification` for the class line at the top.)

## See also

`refactor: separate alert rendering from failure detection logic` — keep detectors pure.

## Padding

Templates belong in this module, not in `try/catch` blocks. When localization is
required, pass message keys and resolve in the renderer, not in Spark jobs.

## End

This doc is intentionally formatted for a medium-sized change set in the reliability
and alerting track.
