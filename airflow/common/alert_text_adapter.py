# Maps failure classification output to the same string shapes as the JVM
# `AlertBodyRenderer` (Slack markdown, PagerDuty single-line, email).
# The JVM project remains the source of truth for field ordering; this module
# exists so Airflow tasks can build lightweight previews without a Scala bridge.
from __future__ import annotations

from dataclasses import dataclass
from typing import List


@dataclass(frozen=True)
class FormattedPreview:
    slack: str
    pagerduty: str


def from_details(title: str, details: List[str], runbook: str) -> FormattedPreview:
    body = "\n".join(f"• {d}" for d in details)
    sl = f"*{title}*\n{body}\n<{runbook}|Runbook>"
    pd = f"{title} (preview) len={len(details)}"
    return FormattedPreview(slack=sl, pagerduty=pd)
