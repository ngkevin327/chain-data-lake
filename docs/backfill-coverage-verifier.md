# Backfill chain coverage verifier

`BackfillChainCoverageVerifier` counts unique calendar days covered by completed
`[start, end]` slices and compares the total to the inclusive range between the
target `min_ds` and `max_ds` for a `(chain, dataset)`.

## Operator workflow

* Collect slice bounds from the backfill log or S3 completion markers, sorted
  and **non-overlapping** in steady state; overlaps are de-duplicated by day.
* Call `verifyWindow` with the historical window the program committed to
  deliver. If `isComplete` is false, extend slices for the missing sub-ranges
  (see gap tooling elsewhere).

## Limits

* Day-granularity only; sub-day replays are out of scope for this helper.
* Does not check row counts, only date coverage.
