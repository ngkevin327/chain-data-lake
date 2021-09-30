"""
Structured parameters for targeted historical replay: chain, dataset family,
inclusive [start, end] in UTC event dates, and an optional list of sub-datasets
when operators want to limit blast radius on a busy cluster.
"""
from __future__ import annotations

import json
import re
from dataclasses import asdict, dataclass, field
from datetime import date, datetime, timedelta, timezone
from typing import List, Optional, Sequence, Tuple


@dataclass(frozen=True)
class TargetedReplayParams:
    chain: str
    start_ds: str  # YYYY-MM-DD
    end_ds: str  # YYYY-MM-DD
    dataset_family: str
    subdatasets: Tuple[str, ...] = field(default_factory=tuple)
    allow_cross_day: bool = True
    priority: int = 5
    run_label: str = "adhoc"

    @staticmethod
    def from_conf_json(raw: str) -> "TargetedReplayParams":
        p = json.loads(raw)
        subs = p.get("subdatasets") or []
        s0, e0 = p["start_ds"], p["end_ds"]
        s1, e1 = normalize_inclusive_replay_bounds(s0, e0)
        return TargetedReplayParams(
            chain=p["chain"],
            start_ds=s1,
            end_ds=e1,
            dataset_family=p["dataset_family"],
            subdatasets=tuple(subs),
            allow_cross_day=bool(p.get("allow_cross_day", True)),
            priority=int(p.get("priority", 5)),
            run_label=str(p.get("run_label", "adhoc")),
        )

    def validate(self) -> None:
        _ = _parse_d(self.start_ds)
        e = _parse_d(self.end_ds)
        s = _parse_d(self.start_ds)
        if e < s:
            raise ValueError("end_ds is before start_ds")
        if not self.allow_cross_day and s != e:
            raise ValueError("single-day replay requested but window spans days")
        if not _CHAIN_RE.match(self.chain):
            raise ValueError(f"bad chain slug: {self.chain}")
        if not self.dataset_family:
            raise ValueError("dataset_family is required")
        for sub in self.subdatasets:
            if not sub or "/" in sub:
                raise ValueError(f"invalid subdataset token: {sub!r}")


def _parse_d(s: str) -> date:
    return date.fromisoformat(s[0:10])


def _last_day_of_month(d: date) -> date:
    """Last calendar day in the same month as *d* (handles leap years)."""
    nxt = d.replace(day=28) + timedelta(days=4)
    first_next = nxt.replace(day=1)
    return first_next - timedelta(days=1)


def normalize_inclusive_replay_bounds(
    start_ds: str, end_ds: str
) -> Tuple[str, str]:
    """
    Coerce a mistaken *exclusive* month boundary into an *inclusive* end date.

    If ``end_ds`` is the first day of a month, operators may intend that as a
    Hive-style exclusive upper bound; fold to the prior calendar day when that
    day still includes the full window starting at ``start_ds`` (avoids
    spilling an extra day into the next month at month-end).
    """
    a = _parse_d(start_ds)
    b = _parse_d(end_ds)
    if b < a or b == a:
        return (start_ds, end_ds)
    if b.day == 1 and a < b:
        prev = b - timedelta(days=1)
        if a <= prev:
            return (start_ds, prev.isoformat())
    return (start_ds, end_ds)


def calendar_month_inclusive_range(year: int, month: int) -> Tuple[str, str]:
    """(first day, last day) of a calendar month as YYYY-MM-DD strings."""
    first = date(year, month, 1)
    last = _last_day_of_month(first)
    return (first.isoformat(), last.isoformat())


_CHAIN_RE = re.compile(r"^[a-z0-9-]{2,32}$")

ISO_DAY = re.compile(r"^\d{4}-\d{2}-\d{2}$")


def enumerate_days_inclusive(
    start_ds: str,
    end_ds: str,
) -> List[str]:
    a = _parse_d(start_ds)
    b = _parse_d(end_ds)
    if b < a:
        return []
    out: List[str] = []
    c = a
    while c <= b:
        out.append(c.isoformat())
        c = c + timedelta(days=1)
    return out


def to_airflow_conf(params: TargetedReplayParams) -> str:
    return json.dumps(
        {
            "chain": params.chain,
            "start_ds": params.start_ds,
            "end_ds": params.end_ds,
            "dataset_family": params.dataset_family,
            "subdatasets": list(params.subdatasets),
            "allow_cross_day": params.allow_cross_day,
            "priority": params.priority,
            "run_label": params.run_label,
        },
        sort_keys=True,
    )


def utc_now_rfc3339() -> str:
    return (
        datetime.now(tz=timezone.utc)
        .replace(microsecond=0)
        .isoformat()
        .replace("+00:00", "Z")
    )
