# Full-layer reconciliation report

`FullLayerReconciliationReport` turns coarse row counts for bronze, silver, and
gold into a one-line operator message and a boolean gate. It is meant for
post-backfill spot checks, not as a substitute for key-level equality tests.

## How to use

* Build `LayerSnapshot` from job metrics or `count()` on pruned windows.
* Call `describe` for log lines and runbooks; call `passGate` when wiring a
  non-blocking quality gate in Airflow.
* `compressionRatio` is informational (gold over bronze) for aggregate outputs.

## Caveats

* Mismatched partition filters can make counts look false-negative; always align
  `chain` and `ds` filters across layers.
* Very small bronze windows can produce noisy ratios; require minimum row floors
  in automation.
