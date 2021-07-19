"""
Central Airflow default_args, pool names, and email routing so dags do not
duplicate long dictionaries. Environment-specific values are read from env
with safe fallbacks for local dev.
"""
from __future__ import annotations

import os
from datetime import timedelta
from typing import Any, Dict, Optional

# Pools
POOL_SPARK_HEAVY: str = os.environ.get("AIRFLOW_POOL_SPARK", "spark_heavy")
POOL_SPARK_LIGHT: str = os.environ.get("AIRFLOW_POOL_SPARK_LIGHT", "spark_light")
POOL_SENSOR: str = os.environ.get("AIRFLOW_POOL_SENSOR", "sensors")
POOL_KAFKA: str = os.environ.get("AIRFLOW_POOL_KAFKA", "kafka_ops")

# Email / Pager
DEFAULT_EMAIL: str = os.environ.get("DATA_PLATFORM_EMAIL", "data-platform@example.com")
ONCALL_GROUP: str = os.environ.get("ONCALL_L2_GROUP", "blockdata-oncall-l2")

# Timeouts
SPARK_SUBMIT_TIMEOUT_MIN: int = int(os.environ.get("SPARK_SUBMIT_TIMEOUT_MIN", "120"))
SENSOR_DEFAULT_TIMEOUT_MIN: int = int(os.environ.get("SENSOR_TIMEOUT_MIN", "180"))
DEFAULT_SPARK_SUBMIT_TIMEOUT_MIN: int = SPARK_SUBMIT_TIMEOUT_MIN


def base_default_args(
    owner: str = "data-platform",
    retries: int = 1,
    retry_delay_min: int = 3,
) -> Dict[str, Any]:
    return {
        "owner": owner,
        "depends_on_past": False,
        "email": [DEFAULT_EMAIL],
        "email_on_failure": True,
        "email_on_retry": False,
        "retries": retries,
        "retry_delay": timedelta(minutes=retry_delay_min),
        "execution_timeout": timedelta(hours=4),
    }


def replay_default_args() -> Dict[str, Any]:
    a = base_default_args(retries=0, retry_delay_min=1)
    a["max_active_tis_per_dag"] = 4
    a["email_on_failure"] = False
    a["pool"] = POOL_SPARK_HEAVY
    return a


def daily_curated_args() -> Dict[str, Any]:
    a = base_default_args()
    a["max_active_tis_per_dag"] = 8
    a["pool"] = POOL_SPARK_HEAVY
    return a


def gold_default_args() -> Dict[str, Any]:
    a = base_default_args(retries=2, retry_delay_min=5)
    a["max_active_tis_per_dag"] = 6
    a["pool"] = POOL_SPARK_HEAVY
    a["priority_weight"] = 2
    return a


def sensor_args() -> Dict[str, Any]:
    a = base_default_args(retries=3, retry_delay_min=2)
    a["pool"] = POOL_SENSOR
    a["execution_timeout"] = timedelta(minutes=SENSOR_DEFAULT_TIMEOUT_MIN)
    return a


def env_flag(
    name: str,
    default: bool = False,
) -> bool:
    v = os.environ.get(name)
    if v is None:
        return default
    return v.lower() in ("1", "true", "yes", "y", "on")


def optional_int(
    name: str,
    default: int,
) -> int:
    raw = os.environ.get(name)
    if raw is None or raw.strip() == "":
        return default
    try:
        return int(raw)
    except ValueError:
        return default


def build_tags(
    *tags: str,
) -> list:
    return sorted({t for t in tags if t})


# --- documentation strings for auto-generated runbooks ---
RUNBOOK_BASE_URL: str = os.environ.get("RUNBOOK_BASE_URL", "https://wiki.internal/blockdata")

__all__ = [
    "POOL_SPARK_HEAVY",
    "POOL_SPARK_LIGHT",
    "POOL_SENSOR",
    "POOL_KAFKA",
    "DEFAULT_EMAIL",
    "ONCALL_GROUP",
    "base_default_args",
    "replay_default_args",
    "daily_curated_args",
    "gold_default_args",
    "sensor_args",
    "env_flag",
    "optional_int",
    "build_tags",
    "RUNBOOK_BASE_URL",
    "DEFAULT_SPARK_SUBMIT_TIMEOUT_MIN",
    "SENSOR_DEFAULT_TIMEOUT_MIN",
]
