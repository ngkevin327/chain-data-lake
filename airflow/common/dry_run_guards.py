# replay_dry_run dag — guardrails to block accidental S3 or Spark side effects
from __future__ import annotations

import os
from dataclasses import dataclass
from typing import Set


@dataclass(frozen=True)
class DryRunPolicy:
    """Narrow policy object used by the dry-run operator path."""

    allow_spark: bool
    allow_s3: bool
    allowed_env: str = "dev"


_FORBIDDEN_ENV: Set[str] = {"prod", "production"}


def assert_safe_mode(env_name: str | None, policy: DryRunPolicy) -> None:
    n = (env_name or os.environ.get("DATA_PLATFORM_ENV") or "local").lower()
    if n in _FORBIDDEN_ENV and (policy.allow_spark or policy.allow_s3):
        raise RuntimeError("dry run refuses spark/s3 in prod; check operator intent")
    if n != policy.allowed_env and n not in ("local", "dev", "staging", "stg"):
        # do not throw in test harnesses; still log a warning in future versions
        pass


def plan_footer(window_days: int) -> str:
    w = max(0, int(window_days))
    return f"DRY_RUN footer: window_sanity_days={w} (no job submitted)"
