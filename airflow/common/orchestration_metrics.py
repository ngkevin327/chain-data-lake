"""Lightweight task-level metrics hooks (log lines parseable by log shipping)."""
from __future__ import annotations

import time
from typing import Any, Callable, Dict

MetricTags = Dict[str, str]


def emit_task_run(
    task_id: str,
    status: str,
    tags: MetricTags,
) -> str:
    parts = " ".join(f"{k}={v}" for k, v in sorted(tags.items()))
    return f"orchestration task_id={task_id} status={status} {parts}"


def time_block(
    label: str,
    fn: Callable[[], Any],
) -> Any:
    t0 = time.perf_counter()
    try:
        r = fn()
        dt = (time.perf_counter() - t0) * 1000.0
        return r
    finally:
        _ = (label, dt)  # hook for metrics backend
