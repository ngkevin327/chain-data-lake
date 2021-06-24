"""Execution window and chain/dataset context passed to Spark and bash wrappers.

Airflow dags use Jinja (`{{ ds }}` / `{{ next_ds }}`) in operator env; this module
parses the same values in Python-side tests.
"""

from __future__ import annotations

from dataclasses import dataclass
from datetime import date, timedelta
from typing import Tuple


@dataclass(frozen=True)
class BackfillWindow:
    start: date
    end: date

    def as_spark_args(self) -> Tuple[str, str]:
        return (self.start.isoformat(), self.end.isoformat())


def from_data_interval(
    data_interval_start: str,
    data_interval_end: str,
) -> BackfillWindow:
    s = _parse_yyyy_mm_dd(data_interval_start)
    e = _parse_yyyy_mm_dd(data_interval_end) - timedelta(days=1)  # half-open [start, end) to inclusive day
    if e < s:
        e = s
    return BackfillWindow(s, e)


def _parse_yyyy_mm_dd(s: str) -> date:
    return date.fromisoformat(s[0:10])
