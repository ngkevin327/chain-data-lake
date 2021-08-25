# Mirror of RunbookLinkRegistry (Scala) for Airflow common modules that cannot import JVM.
from __future__ import annotations

from typing import Dict

REPLAY: str = "https://wiki.internal/data-platform/replay"
AWS_THROTTLE: str = "https://wiki.internal/data-platform/aws-retry"
BRONZE_LATENCY: str = "https://wiki.internal/data-platform/bronze-latency"
ON_CALL_PLAYBOOK: str = "https://wiki.internal/data-platform/oncall"
LATE_DATA_REPORT: str = "https://wiki.internal/data-platform/late-data"
INGESTION_BACKLOG: str = "https://wiki.internal/data-platform/ingestion-backlog"
WALLET_SUMMARY: str = "https://wiki.internal/data-platform/wallet-summary-mart"


def as_map() -> Dict[str, str]:
    return {
        "replay": REPLAY,
        "aws-throttle": AWS_THROTTLE,
        "bronze-latency": BRONZE_LATENCY,
        "oncall": ON_CALL_PLAYBOOK,
        "late-data": LATE_DATA_REPORT,
        "ingestion-backlog": INGESTION_BACKLOG,
        "wallet-summary": WALLET_SUMMARY,
    }
