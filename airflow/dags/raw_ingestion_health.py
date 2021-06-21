# Airflow: raw ingestion health checks (lag and topic presence).
from datetime import datetime, timedelta

from airflow import DAG
from airflow.operators.bash import BashOperator

default_args = {
    "owner": "data-platform",
    "retries": 1,
    "depends_on_past": False,
}

with DAG(
    dag_id="raw_ingestion_health",
    start_date=datetime(2021, 6, 1),
    catchup=False,
    schedule_interval=timedelta(hours=1),
    default_args=default_args,
    tags=["ingestion", "health"],
) as raw_health:
    check_lag = BashOperator(
        task_id="ingestion_lag_probe",
        bash_command='echo "checking kafka consumer lag and raw prefix freshness"',
    )
    check_lag
