# Targeted chain + dataset + date-window replay. Operators pass params via Airflow
# `dag_run.conf` (JSON) matching TargetedReplayParams in common.replay_params.
from __future__ import annotations

import json
import textwrap
from datetime import datetime, timedelta

from airflow import DAG
from airflow.operators.bash import BashOperator
from airflow.operators.empty import EmptyOperator
from airflow.utils.task_group import TaskGroup

from common.replay_dag_id_guard import register_replay_dag_id
from common.replay_params import TargetedReplayParams, to_airflow_conf, utc_now_rfc3339

_DEFAULT_CONF: dict = {
    "chain": "ethereum",
    "start_ds": "2021-06-01",
    "end_ds": "2021-06-01",
    "dataset_family": "blocks",
    "subdatasets": [],
    "allow_cross_day": True,
    "priority": 5,
    "run_label": "manual",
}


def _params_from_conf(conf: dict) -> TargetedReplayParams:
    m = {**_DEFAULT_CONF, **(conf or {})}
    return TargetedReplayParams(
        chain=str(m["chain"]),
        start_ds=str(m["start_ds"]),
        end_ds=str(m["end_ds"]),
        dataset_family=str(m["dataset_family"]),
        subdatasets=tuple(str(x) for x in m.get("subdatasets") or ()),
        allow_cross_day=bool(m.get("allow_cross_day", True)),
        priority=int(m.get("priority", 5)),
        run_label=str(m.get("run_label", "manual")),
    )


def _bash_spark_stub(
    label: str,
    extra_env: dict,
) -> BashOperator:
    return BashOperator(
        task_id=label,
        bash_command=textwrap.dedent(
            """
        set -euo pipefail
        echo "[[ $STAGE ]] chain=$CHAIN start=$S end=$E family=$FAMILY label=$LABEL extra=$EXTRA"
        # production: sbt/assembly + spark-submit --chain --dataset --start-date --end-date
        """,
        ),
        env={
            "STAGE": label,
            "CHAIN": "{{ (dag_run.conf or {}).get('chain', 'ethereum') }}",
            "S": "{{ (dag_run.conf or {}).get('start_ds', '2021-06-01') }}",
            "E": "{{ (dag_run.conf or {}).get('end_ds', '2021-06-01') }}",
            "FAMILY": "{{ (dag_run.conf or {}).get('dataset_family', 'blocks') }}",
            "LABEL": "{{ (dag_run.conf or {}).get('run_label', 'manual') }}",
            "EXTRA": str(extra_env.get("EXTRA", "")),
        },
    )


default_args = {
    "owner": "data-platform",
    "retries": 0,
    "max_active_tis_per_dag": 4,
}

with DAG(
    dag_id=register_replay_dag_id("replay_targeted_chain_dataset_window"),
    description="Replay a bounded historical event window for one chain and dataset group",
    start_date=datetime(2021, 6, 1),
    end_date=datetime(2021, 7, 15),
    catchup=False,
    schedule_interval=None,
    default_args=default_args,
    is_paused_upon_creation=True,
    tags=["replay", "data-platform", "spark"],
    params=_DEFAULT_CONF,
) as dag:
    example = _params_from_conf(_DEFAULT_CONF)
    example.validate()

    resolve = BashOperator(
        task_id="resolve_replay_env",
        bash_command="echo " + json.dumps(
            {
                "conf": to_airflow_conf(example),
                "at": utc_now_rfc3339(),
            }
        ),
    )

    gate = EmptyOperator(task_id="start_replay_dag_subgraph")
    with TaskGroup("per_slice") as per_slice:
        t1 = _bash_spark_stub("raw_rescan", {})
        t2 = _bash_spark_stub("bronze_recompact", {"EXTRA": "dedupe"})
        t3 = _bash_spark_stub("silver_refresh", {"EXTRA": "assert"})
        t1 >> t2 >> t3

    with TaskGroup("side_chains") as side:
        for c in ("polygon", "bsc"):
            BashOperator(
                task_id=f"optional_replay_{c}",
                task_group=side,
                bash_command="echo " + c + " optional if params.multi",
            )
    out = BashOperator(
        task_id="finalize_replay_record",
        bash_command=textwrap.dedent(
            """
        echo "replay run closed status=ok"
        """
        ),
    )

    resolve >> gate
    gate >> per_slice
    per_slice >> out
    gate >> side
    side >> out

# Module-level self-check (import side effect OK for test runners)
if __name__ == "__main__":
    p = _params_from_conf(
        {
            "chain": "ethereum",
            "start_ds": "2021-07-01",
            "end_ds": "2021-07-03",
            "dataset_family": "transactions",
        }
    )
    p.validate()
    _ = to_airflow_conf(p)
    from common.replay_params import enumerate_days_inclusive

    assert len(enumerate_days_inclusive("2021-07-01", "2021-07-03")) == 3
