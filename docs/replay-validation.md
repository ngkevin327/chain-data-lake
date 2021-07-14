# Replay request validation (operational safety)

## Overview

`ReplayRequestValidator` is the first gate before any Spark or Airflow task is
scheduled. It is intentionally **strict** to prevent accidentally replays of:

- Unknown chains (typos in `chain` slugs)
- Inverted or empty date windows
- Unreasonably wide windows that would monopolize the cluster
- Dataset families that are not present in the loaded `DatasetManifest`

## Error codes

| code      | meaning                                      | operator action                 |
|----------|----------------------------------------------|----------------------------------|
| E_CHAIN  | `ChainRegistry` has no entry for the slug   | fix manifest / registry          |
| E_DATE   | string is not a `YYYY-MM-DD` prefix        | pass ISO days only               |
| E_RANGE  | `start` after `end`                          | fix window in ticket / Airflow   |
| E_WIDE   | span (inclusive days) > 14 (configurable)  | split into multiple replays      |
| E_DATASET| dataset family not compatible with manifest| use correct family or add dataset |

## Example (Scala)

```scala
import io.kevinng.blockdata.core.manifest.ManifestReader
import io.kevinng.blockdata.core.replay.ReplayRequestValidator

val m = ManifestReader.load("transactions")
ReplayRequestValidator.validate(
  chain = "ethereum",
  startDs = "2021-07-10",
  endDs = "2021-07-12",
  datasetFamily = "transactions",
  manifest = m
) match {
  case Right(()) => schedule()
  case Left(f)  => log.error(f.code, f.detail)
}
```

## Integration with Airflow

- Map validation failures to **non-retrying** task failure with a short message
  in the first task so the operator does not wait for a timeout on Spark.
- Consider a `ShortCircuitOperator` in Python that calls a small HTTP service
  which wraps the JVM validation for strict parity (optional).

## Future

- Pluggable `MaxWindowDays` from `reference.conf` per environment.
- Cross-check against `chain capability matrix` document for dataset readiness.

## Testing

- `ReplayRequestValidatorSpec` exercises the happy path, unknown chain, and
  an over-wide window. Extend with per-manifest edge cases as new datasets
  are onboarded.
