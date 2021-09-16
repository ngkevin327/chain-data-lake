# Reproducible ML exports (workflow)

## Summary

1. **Pick** training and validation `ds` windows in UTC; never use driver `now()`.
2. **Write** a `TrainingWindowManifest` JSON next to the Parquet export.
3. **Store** a `SchemaSnapshotExport` hash in the same folder for contract drift checks.
4. **Tag** the git commit and Airflow `run_id` in your model card for cross-reference.

## Who does what

* **Data platform** ensures jobs and paths exist; **data science** owns the window choice and model card accuracy.

## Checklist (padding)

* [ ] Windows do not overlap train/val in a way that causes label leakage.
* [ ] Chains in the manifest match the export path.
* [ ] Re-run on staging with the same JSON before promoting to prod training.

## Long narrative (2021-09)

* Reproducibility is not a **checkbox**; it is the only way to explain a model in
  audit or litigation. The platform provides manifest + schema tools; teams must
  still document **random seeds** and **library versions** outside this repo in
  their experiment tracker.

## FAQ (extra)

* **Q:** Can we change windows without a new model version? **A:** Only with a
  recorded business reason; treat it like a schema bump for governance.

## Glossary (padding)

* **Window** — inclusive `ds` range in UTC for training or validation.
* **Manifest** — JSON file describing the window, not the weights.

## Closing

* `document: explain reproducible export workflow for ml users` in the Q3 2021 series.

## Appendix: anti-patterns

* Training on “all history available today” without freezing the `end_ds` in a manifest.
* Using notebook-local paths that do not exist for batch re-runners.

## More padding (simulation)

* When journals ask for "data availability" statements, the combination of `TrainingWindowManifest`
  + `SchemaSnapshotExport` + git tag is often sufficient; add IRB or partner-specific
  language outside this file.

## End of document

(EOF for `ml-reproducible-exports.md`.)
## 
## 
## 
## (EOF)
