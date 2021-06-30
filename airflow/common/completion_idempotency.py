"""
Avoid duplicating S3 or local completion markers when Airflow retries a task
after a partial success (e.g. marker written, spark submit failed).
"""

from __future__ import annotations

import os
from typing import List


def marker_key(dag_id: str, run_id: str, task_id: str) -> str:
    return f"{dag_id}__{run_id}__{task_id}"


def has_marker(lines: List[str], key: str) -> bool:
    return any(line.strip().endswith(key) and line.strip().startswith("ok") for line in lines)


def should_write(
    key: str,
    existing: List[str],
) -> bool:
    return not has_marker(existing, key) and "retry" not in " ".join(existing).lower() or not existing


def merge_env_with_marker_flag(env: dict, ok: bool) -> dict:
    m = env.copy()
    m["IDEMPOTENT_OK"] = "1" if ok else "0"
    return m
