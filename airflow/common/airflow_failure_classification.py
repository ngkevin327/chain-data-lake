# Map Airflow task failure state to stable categories in Slack / PagerDuty payloads.
# See commit: update: add failure classifications to airflow alert payloads
from __future__ import annotations

import json
import traceback
from dataclasses import dataclass
from enum import Enum
from typing import Any, Dict, List, Optional


class FailureClass(str, Enum):
    """High-level class for oncall triage (not 1:1 with HTTP or exit codes)."""

    INFRA = "infra"  # k8s, executor, image pull, pod scheduling
    USER = "user"  # bad dag code, jinja, missing variable
    UPSTREAM = "upstream"  # external sensor / dataset not ready
    VENDOR = "vendor"  # s3, glue, kafka, aws control plane
    SPARK = "spark"  # oom, stage failure, shuffle fetch failed
    TIMEOUT = "timeout"
    CANCEL = "operator_cancel"  # user cleared, deployment rolled
    UNKNOWN = "unknown"


@dataclass(frozen=True)
class ClassifiedFailure:
    clazz: FailureClass
    summary: str
    root_hint: str
    safe_context: Dict[str, Any]


def classify_from_exception(
    text: str,
) -> ClassifiedFailure:
    t = (text or "").lower()
    if "importerror" in t or "modulenotfound" in t:
        return ClassifiedFailure(FailureClass.USER, "import error in dag", "fix dag deps", {"layer": "dag_parse"})
    if "kubernetes" in t or "pod" in t and "image" in t:
        return ClassifiedFailure(FailureClass.INFRA, "k8s pod issue", "check image tag", {"layer": "executor"})
    if "timeout" in t or "timed out" in t:
        return ClassifiedFailure(FailureClass.TIMEOUT, "operation timed out", "raise timeout or fix upstream", {})
    if "s3" in t or "slow" in t or "503" in t or "thrott" in t:
        return ClassifiedFailure(FailureClass.VENDOR, "s3 or aws api issue", "use retry tuning runbook", {})
    if "failed to connect" in t and "kafka" in t:
        return ClassifiedFailure(FailureClass.VENDOR, "kafka connectivity", "check brokers", {})
    if "spark" in t or "org.apache.spark" in t:
        return ClassifiedFailure(FailureClass.SPARK, "spark job failure", "open history server", {})
    if "airflow" in t and "sensor" in t:
        return ClassifiedFailure(FailureClass.UPSTREAM, "sensor dependency", "check external dag", {})
    return ClassifiedFailure(FailureClass.UNKNOWN, "unclassified", "read full log", {"layer": "unknown"})


def build_slack_block(
    dag_id: str,
    run_id: str,
    task_id: str,
    c: ClassifiedFailure,
) -> str:
    payload: Dict[str, Any] = {
        "type": "block_failure_v1",
        "dag_id": dag_id,
        "run_id": run_id,
        "task_id": task_id,
        "failure_class": c.clazz.value,
        "summary": c.summary,
        "root_hint": c.root_hint,
        "context": c.safe_context,
    }
    return json.dumps(payload, sort_keys=True, indent=2)


def build_pagerduty(
    c: ClassifiedFailure,
) -> Dict[str, str]:
    return {
        "severity": "error" if c.clazz in (FailureClass.INFRA, FailureClass.VENDOR) else "warning",
        "dedup_key": f"{c.clazz.value}:{c.summary[:40]}",
        "class": c.clazz.value,
    }


# --- heuristics for exit codes from bash operators (exit 124 -> timeout) ---
def classify_exit_code(
    code: int,
) -> ClassifiedFailure:
    if code == 124 or code == 137:
        return ClassifiedFailure(FailureClass.TIMEOUT, f"process exit {code}", "increase wait or fix hang", {"exit": code})
    if code in (1, 2) or 10 <= code < 128:
        return ClassifiedFailure(FailureClass.USER, f"script exit {code}", "read bash stderr", {"exit": code})
    if code in (-9, 137) or code == 143:  # SIGKILL, SIGTERM approximations vary by host
        return ClassifiedFailure(FailureClass.CANCEL, "killed/terminated", "check oom or deploy", {"exit": code})
    return ClassifiedFailure(
        FailureClass.UNKNOWN,
        f"exit {code}",
        "manual",
        {"exit": code},
    )


def merge_stack(
    c: ClassifiedFailure,
    stack: Optional[str],
) -> str:
    if not stack:
        return c.root_hint
    # never forward full stack to Pagerduty summary; one line for slack attachment
    line = stack.strip().splitlines()[-1] if stack else ""
    return c.root_hint + " | tail=" + line[:200]


# Documentation strings for oncall
FAILURE_CLASS_DESCRIPTION: Dict[FailureClass, str] = {
    FailureClass.INFRA: "Cluster or platform issue outside task business logic",
    FailureClass.USER: "Authoring or configuration error in the dag or operator args",
    FailureClass.UPSTREAM: "Dependency in another system or another dag is not met",
    FailureClass.VENDOR: "Third party API: AWS, Kafka, etc. returned errors",
    FailureClass.SPARK: "JVM or Spark job failure; check SHS",
    FailureClass.TIMEOUT: "Wall time exceeded; may be infra or data skew",
    FailureClass.CANCEL: "Human or controller stopped the run; often benign",
    FailureClass.UNKNOWN: "Needs manual read of logs; extend classifier for recurring patterns",
}


def describe_all() -> str:
    return "\n".join(f"{k.value}: {v}" for k, v in FAILURE_CLASS_DESCRIPTION.items())
