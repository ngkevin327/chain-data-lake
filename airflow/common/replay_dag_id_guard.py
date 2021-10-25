"""
Guard against duplicate Airflow ``dag_id`` values when several replay-related DAG
modules are loaded in the same scheduler process (e.g. multiple factory passes
or overlapping backport branches).
"""
from __future__ import annotations

import threading
from typing import Set

_lock = threading.Lock()
_registered: Set[str] = set()


def register_replay_dag_id(dag_id: str) -> str:
    """
    Returns *dag_id* if it is the first registration in this process, else raises.

    Use this for static replay DAG definitions so a mistaken copy-paste in the
    same branch cannot create two ``DAG`` objects with the same identifier.
    """
    with _lock:
        if dag_id in _registered:
            raise ValueError(
                f"duplicate Airflow dag_id in replay build: {dag_id!r} "
                f"already registered; use a run_label suffix in conf or a distinct module"
            )
        _registered.add(dag_id)
    return dag_id


def reset_replay_dag_ids_for_tests() -> None:
    with _lock:
        _registered.clear()
