# Gold-layer daily and hourly aggregates after silver curation.
from __future__ import annotations

import textwrap
from datetime import datetime, timedelta
from typing import Tuple

from airflow import DAG
from airflow.operators.bash import BashOperator
from airflow.operators.empty import EmptyOperator
from airflow.sensors.external_task import ExternalTaskSensor
from airflow.utils.task_group import TaskGroup

from common.connections import AWS_CONN_ID
from common.defaults import build_tags, gold_default_args
from common.execution import from_data_interval
from dags.gold_task_factory import build_gold_chain_group

UPSTREAM_DAG: str = "curated_bronze_silver"
GOLD_CHAINS: Tuple[str, ...] = ("ethereum", "polygon", "bsc")
GOLD_JOBS: Tuple[str, ...] = (
    "DailyChainActivityJob",
    "HourlyActivityAggregateJob",
    "WalletActivityAggregateJob",
    "TransactionVelocityFeatureJob",
)


def _as_template_ds() -> str:
    return "{{ ds }}"


with DAG(
    dag_id="curated_gold_daily",
    description="Gold aggregates after silver curation completes",
    start_date=datetime(2021, 6, 5),
    catchup=False,
    schedule_interval=timedelta(days=1),
    default_args=gold_default_args(),
    max_active_runs=1,
    tags=build_tags("gold", "athena", "data-platform", "ml-features"),
) as gold_dag:
    wait_silver = ExternalTaskSensor(
        task_id="wait_silver_ethereum",
        external_dag_id=UPSTREAM_DAG,
        external_task_id="silver_ethereum_transactions",
        allowed_states=["success"],
        failed_states=["failed", "skipped"],
        mode="reschedule",
        timeout=60 * 90,
        poke_interval=60,
    )

    explain = BashOperator(
        task_id="emit_gold_window",
        bash_command=textwrap.dedent(
            """
        set -e
        echo "gold window s=${S} e=${E} conn=${C}"
        echo "throttle: gold task group fans out per chain; tune POOL in defaults"
        """
        ),
        env={
            "S": _as_template_ds(),
            "E": _as_template_ds(),
            "C": AWS_CONN_ID,
        },
    )

    gate = EmptyOperator(task_id="start_gold_stage")

    with TaskGroup("gold_by_chain") as ggrp:
        ts = _as_template_ds()
        out_tasks = build_gold_chain_group(ggrp, GOLD_CHAINS, ts, ts, GOLD_JOBS)

    join = EmptyOperator(task_id="gold_stage_complete")
    athena_ddl = BashOperator(
        task_id="post_write_athena_ddl",
        bash_command=textwrap.dedent(
            """
        set -e
        echo "optional Athena DDL / Glue for new partitions; honor manifest generate-gold-ddl"
        """,
        ),
    )

    notify = BashOperator(
        task_id="notify_stakeholder_channels",
        bash_command="echo gold-refresh " + "ds=" + _as_template_ds() + " ok=1",
    )

    wait_silver >> explain >> gate >> ggrp >> join >> athena_ddl >> notify
    for t in out_tasks:
        t  # keep Python references for static analyzers; graph via TaskGroup children

# Validate execution helper
if __name__ == "__main__":
    w = from_data_interval("2021-08-10T00:00:00+00:00", "2021-08-11T00:00:00+00:00")
    _ = w.start, w.end
