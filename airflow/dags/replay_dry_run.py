# Dry-run mode: prints the task graph and spark-submit args without side effects.
from __future__ import annotations

import json
import textwrap
from datetime import datetime, timedelta
from typing import Any, Dict, List, Tuple

from airflow import DAG
from airflow.operators.bash import BashOperator
from airflow.operators.python import PythonOperator

from common.dry_run_guards import DryRunPolicy, assert_safe_mode, plan_footer
from common.replay_params import TargetedReplayParams, to_airflow_conf, utc_now_rfc3339

DRY_RUN = True
_DRY_POLICY = DryRunPolicy(allow_spark=False, allow_s3=False, allowed_env="dev")


def _plan(templates: List[Tuple[str, str]]) -> str:
    return "\n".join(f"{a}: {b}" for a, b in templates)


def _emit(**context) -> None:
    c = context.get("dag_run")
    conf = (c.conf if c else {}) or {}
    assert_safe_mode(str(conf.get("env")), _DRY_POLICY)
    p = TargetedReplayParams(
        chain=str(conf.get("chain", "ethereum")),
        start_ds=str(conf.get("start_ds", "2021-07-01")),
        end_ds=str(conf.get("end_ds", "2021-07-01")),
        dataset_family=str(conf.get("dataset_family", "blocks")),
    )
    p.validate()
    print("DRY_RUN plan", to_airflow_conf(p), "at", utc_now_rfc3339())
    print(plan_footer(1))


default_args = {
    "owner": "data-platform",
    "retries": 0,
}

with DAG(
    dag_id="replay_dry_run",
    start_date=datetime(2021, 8, 1),
    catchup=False,
    schedule_interval=None,
    default_args=default_args,
    tags=["replay", "dry-run"],
) as dag:
    dry = PythonOperator(
        task_id="print_replay_plan",
        python_callable=_emit,
    )
    stub = BashOperator(
        task_id="dry_run_bash_stub",
        bash_command=textwrap.dedent(
            """
        set -e
        if [ "$DRY" = "1" ]; then
          echo "would run spark-submit with conf from prior task"
        else
          echo "unexpected: dry run only"
          exit 1
        fi
        """
        ),
        env={"DRY": "1" if DRY_RUN else "0"},
    )
    explain = BashOperator(
        task_id="explain_operators",
        bash_command="echo " + json.dumps({"mode": "dry-run", "no_s3": True}),
    )
    dry >> stub >> explain
