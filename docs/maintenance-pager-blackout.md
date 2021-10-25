# Alert suppression during maintenance

`maintenance_suppression.py` and `platform.alerting` in `reference.conf` define
an hour-of-day UTC **blackout** (see `maintenance-blackout-start-hour-utc` /
`maintenance-blackout-end-hour-utc`).

## Intended consumers

* Smoke-test hooks that re-use production metric streams and should not page SREs
  during a scheduled 2h maintenance where failures are *expected* for brownout.
* Optional wiring in the alert-text adapter: compare `in_maintenance_blackout_utc`
  before escalating from **warning** to **page** for p2+ routes that are not
  data-loss sev-1s.

## Safety

* Never suppress **Sev-1** paths (S3 or Glue unavailability) using this window;
  keep a parallel hard threshold that bypasses blackout.
* The window is inclusive start, exclusive end, except when the hours wrap past
  midnight; see `in_maintenance_blackout_utc` for wrap-around logic.

## Pairing

* Document the runbook in `docs/steady-state-support-runbook.md` and ensure the
  on-call handoff lists which maintenance slots use suppression.
