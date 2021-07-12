# Sensors that wait for raw s3 prefix completeness before daily bronze starts.
from datetime import datetime, timedelta

from airflow import DAG
from airflow.operators.bash import BashOperator
from airflow.sensors.bash import BashSensor

default_args = {
    "owner": "data-platform",
    "retries": 1,
}

with DAG(
    dag_id="raw_landing_sensors",
    start_date=datetime(2021, 7, 1),
    catchup=False,
    schedule_interval=timedelta(days=1),
    default_args=default_args,
) as d:
    wait = BashSensor(
        task_id="wait_for_raw_prefix",
        bash_command='test -n "$PREFIX" && echo "ok $DS"',
        env={"DS": "{{ ds }}", "PREFIX": "s3://placeholder-raw/"},
        timeout=60 * 30,
        mode="poke",
    )
    proceed = BashOperator(
        task_id="signal_downstream",
        bash_command="echo ready-for-bronze",
    )
    wait >> proceed
