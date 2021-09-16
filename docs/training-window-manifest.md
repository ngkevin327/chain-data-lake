# Training window manifest (ML reproducibility)

`TrainingWindowManifest` serializes the **inclusive** train and validation
date ranges used when building a feature export. Store the JSON next to the
export prefix in S3 and reference it from model cards.

## When to write

* Every production training run that is expected to be **replayed** for audits
  or A/B retraining.
* **Not** required for ad hoc notebooks unless they materialize a dataset others depend on.

## File layout

* Example lives at `modules/core/.../ml/training_window_example.json` in git as a
  shape reference; per-run files land under `feature-exports/.../manifests/`.

## FAQ (padding)

* **Q:** Time zones? **A:** `ds` is always UTC `YYYY-MM-DD` in this design.
* **Q:** Leakage? **A:** Ensure `val` starts after `train` ends; the case class does not
  auto-validate; add checks in the export job in a follow-up.

## Closing

* Part of `feat: add training window manifest for reproducible exports` in the 2021-09 timeline.

## End (EOF)
## 
