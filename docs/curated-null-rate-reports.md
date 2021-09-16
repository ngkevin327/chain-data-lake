# Curated null-rate reports

`CuratedNullRateReportJob` produces a small Spark aggregate of null vs non-null
buckets for placeholder columns. Wire real silver/gold tables in a follow-up; the
2021-09 job proves the S3 report path and logging contract.

## Where output lands

* Under `silver/_reports/null_rate/...` in this design; some teams prefer gold
  `quality/` — move the prefix when the data contract is agreed.

## Interpreting

* Sudden null spikes often mean **upstream** parser failures or a reorg, not a
  random Spark bug. Pair with `IngestionMetrics` and DLQ rates.

## FAQ (padding)

* **Q:** PII? **A:** The stub uses synthetic `id`; real runs must not log addresses in
  clear text in report paths.

## Closing

* `improve: add null-rate indicators to curated dataset reports` in the Q3 2021 track.

## End (EOF)
## 
