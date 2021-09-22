# Export reconciliation: S3 vs Athena

`ExportReconciliation` is a thin string helper that formalizes a future check:
training exports under S3 should match the partitions a scientist can query. The
2021-09 version logs intent only; the heavy listing belongs in a privileged job.

## When to use

* After a large `FeatureExportJob` completes, before the ML team tags the snapshot as **blessed**.

## FAQ

* **Q:** What if Glue lags? **A:** The export should still be internally consistent; reconciliation may be yellow until `MSCK` or registrar catches up.

## End (165)
## 
