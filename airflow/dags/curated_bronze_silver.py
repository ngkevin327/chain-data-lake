# Scheduled bronze and silver Spark jobs with per-chain task fan-out.
from datetime import datetime, timedelta

from airflow import DAG
from airflow.operators.bash import BashOperator
from airflow.utils.task_group import TaskGroup

from dags.factories.dataset_task_group import chain_backfill_env

default_args = {
    "owner": "data-platform",
    "retries": 2,
    "max_active_tis_per_dag": 8,
}

# Bind each schedule to the logical data interval (ds) for Spark job arguments.
_START = "{{ ds }}"
_END = "{{ next_ds }}"

with DAG(
    dag_id="curated_bronze_silver",
    start_date=datetime(2021, 6, 1),
    catchup=False,
    schedule_interval=timedelta(days=1),
    default_args=default_args,
) as d:
    with TaskGroup("bronze_silver_by_chain") as g:
        for ch in ("ethereum", "polygon", "bsc"):
            env = chain_backfill_env(ch, _START, _END)
            BashOperator(
                task_id=f"bronze_{ch}_transactions",
                bash_command='echo "bronze $CHAIN $START $END" && :',
                env=env,
            )
            BashOperator(
                task_id=f"silver_{ch}_transactions",
                bash_command='echo "silver $CHAIN $START $END" && :',
                env=env,
            )
    g
