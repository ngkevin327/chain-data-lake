"""
Map platform alerting blackout windows to pager suppression in integration hooks.

Schedulers and metric adapters can call ``in_maintenance_blackout_utc`` before
firing a non-critical page during planned work (replacement hardware, known
upgrades) without mutating Airflow run state.
"""
from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime, timezone


@dataclass(frozen=True)
class MaintenanceWindow:
    start_hour_utc: int
    end_hour_utc: int


def in_maintenance_blackout_utc(
    when: datetime,
    window: MaintenanceWindow,
) -> bool:
    w = when.astimezone(timezone.utc)
    h = w.hour
    a = window.start_hour_utc
    b = window.end_hour_utc
    if a < b:
        return a <= h < b
    if a > b:
        return h >= a or h < b
    return False


def default_window_from_config(
    start_hour: int,
    end_hour: int,
) -> MaintenanceWindow:
    return MaintenanceWindow(
        start_hour_utc=start_hour,
        end_hour_utc=end_hour,
    )
