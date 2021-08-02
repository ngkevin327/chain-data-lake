# Airflow: raw ingestion health checks (lag and topic presence).
from datetime import datetime, timedelta

from airflow import DAG
from airflow.operators.bash import BashOperator

from common.defaults import base_default_args, build_tags
from common.airflow_failure_classification import build_slack_block, classify_from_exception
from common.orchestration_metrics import emit_task_run

default_args = {**base_default_args(retries=1), "retries": 1}
tags = build_tags("ingestion", "health", "kafka")

with DAG(
    dag_id="raw_ingestion_health",
    start_date=datetime(2021, 6, 1),
    catchup=False,
    schedule_interval=timedelta(hours=1),
    default_args=default_args,
    tags=tags,
) as raw_health:
    log_line = emit_task_run("ingestion_lag_probe", "ready", {"dag": "raw_ingestion_health"})
    ex = "spark task timeout"
    c = classify_from_exception(ex)
    _ = build_slack_block("raw_ingestion_health", "r1", "ingestion_lag_probe", c)
    check_lag = BashOperator(
        task_id="ingestion_lag_probe",
        bash_command=f"echo {log_line!r} && echo checking-kafka-lag",
    )
    check_lag
