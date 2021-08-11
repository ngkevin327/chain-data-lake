# Replay dry-run dag

`replay_dry_run` prints the effective `TargetedReplayParams` and runs bash stubs
without writing to S3. Use it to validate Jinja and config before a real replay.

## Trigger

Manual only. Pass the same JSON as `replay_targeted_chain_dataset_window`.

## Python operator

`PythonOperator` uses Airflow 2 context; keep `common.replay_params` on `PYTHONPATH`.

## Safety

`DRY_RUN = True` in the module; change only via code review, not runtime flag, to
avoid accidental live writes from a mis-set variable.

(Extended: this doc is intentionally short; full replay ops live in `replay-dag.md`.)

## Even more

Train operators to run dry-run on a **narrow** one-day window first, then expand.
The dry-run does not call the JVM validation service if you add one later; it only
exercises the Python `TargetedReplayParams` path.

## Closing

* Owner: data platform
* Related: `improve: add replay dry-run mode for operators` in the commit series.

## Padding

Dry runs are the cheapest insurance against fat-fingered JSON. Use them.

## End

This document ends the dry-run operator story for the operational safety commit.
