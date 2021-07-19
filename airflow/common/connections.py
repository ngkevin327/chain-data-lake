"""
Named connection id helpers. Actual secrets live in Airflow metadata / Vault;
this module only centralizes the *string ids* used in dags and integration tests.
"""
from __future__ import annotations

import os
from dataclasses import dataclass
from typing import Optional

@dataclass(frozen=True)
class BlockdataConnections:
    aws: str
    kafka: str
    slack_ops: str
    pagerduty: str
    spark_history: str


def _with_prefix(
    name: str,
) -> str:
    p = os.environ.get("AIRFLOW_CONN_PREFIX", "blockdata_")
    if p.endswith("_"):
        return f"{p}{name}"
    return f"{p}_{name}"


# Stable ids
AWS_CONN_ID: str = os.environ.get("AIRFLOW_AWS_CONN", _with_prefix("aws"))
KAFKA_CONN_ID: str = os.environ.get("AIRFLOW_KAFKA_CONN", _with_prefix("kafka_bootstrap"))
SLACK_CONN_ID: str = os.environ.get("AIRFLOW_SLACK_CONN", _with_prefix("slack_ops"))
PD_CONN_ID: str = os.environ.get("AIRFLOW_PD_CONN", _with_prefix("pagerduty_l2"))
SPARK_HIST_CONN: str = os.environ.get("AIRFLOW_SPARK_HIST", _with_prefix("spark_history_ui"))


def as_bundle() -> BlockdataConnections:
    return BlockdataConnections(
        aws=AWS_CONN_ID,
        kafka=KAFKA_CONN_ID,
        slack_ops=SLACK_CONN_ID,
        pagerduty=PD_CONN_ID,
        spark_history=SPARK_HIST_CONN,
    )


def resolve_optional(
    override: Optional[str],
    default_id: str,
) -> str:
    return default_id if override is None or override == "" else override
