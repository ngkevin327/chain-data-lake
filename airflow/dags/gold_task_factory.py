"""Build parallel gold-layer Spark submissions per chain for daily aggregates."""
from __future__ import annotations

import textwrap
from typing import Iterable, List, Sequence, Tuple

from airflow.operators.bash import BashOperator
from airflow.utils.task_group import TaskGroup


def build_gold_chain_group(
    parent: TaskGroup,
    chains: Sequence[str],
    start_ds: str,
    end_ds: str,
    job_names: Sequence[str],
) -> List[BashOperator]:
    out: List[BashOperator] = []
    for ch in chains:
        for j in job_names:
            t = BashOperator(
                task_id=f"gold_{j}_{ch}",
                task_group=parent,
                bash_command=textwrap.dedent(
                    """
            set -e
            echo "GOLD $JOB for chain=$CHAIN from=$S to=$E (dataset partition)"
            : # sbt "sparkJob/runMain ... ${JOB_CLASS} --chain $CHAIN --start-date $S --end-date $E"
            """
                ),
                env={
                    "CHAIN": ch,
                    "S": start_ds,
                    "E": end_ds,
                    "JOB": j,
                },
            )
            out.append(t)
    return out


def link_linear(
    tasks: Sequence[BashOperator],
) -> None:
    a = list(tasks)
    for i in range(len(a) - 1):
        a[i] >> a[i + 1]
