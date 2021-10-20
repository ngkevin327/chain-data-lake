# Bronze compaction for low-volume chains

Some networks land only a handful of raw files per `ds`. Running the same
compaction fan-out as on `ethereum` burns cluster time without improving read
patterns (files are already small).

`platform.bronze` settings:

* `low-volume-file-threshold` — if the pre-compaction file count is **below** this
  for the active window, treat the run as *low volume*.
* `low-volume-extra-coalesce` — add this many coalesce stages (logical hint to
  job runners) so tiny outputs merge before Glue registration.

## Tuning

* Raise the threshold if operators still see an overwhelming number of
  compaction task attempts on `polygon` testnets.
* If Athena scan sizes grow unexpectedly, back off `extra-coalesce` to avoid
  over-wide row groups in bronze parquet.
