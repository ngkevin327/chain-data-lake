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
        return TargetedReplayParams(
            chain=p["chain"],
            start_ds=p["start_ds"],
            end_ds=p["end_ds"],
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
