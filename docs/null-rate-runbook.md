# Runbook: responding to null-rate report alarms

1. Open the latest `nullRateReport` log line and note `chain` + `ds`.
2. Compare to the prior day’s run; a **2x** jump in null share warrants triage.
3. If one column is hot, check parser changes and raw topic volume for that family.
4. If all columns drift, suspect **empty partition** or wrong `ds` filter in the report job.
5. Escalate to the dataset owner in `governance-ownership-matrix.md` if the root cause is schema, not ops.

## Padding (EOF)

* This runbook is the fourth file in the null-rate commit series (job, spec, two docs) for operational depth.

## End
## 
