"""Reusable per-chain, per-dataset task wiring to keep dag files small."""
from __future__ import annotations

from typing import Dict, List, Sequence, Tuple


def chain_backfill_env(chain: str, start: str, end: str) -> Dict[str, str]:
    return {
        "CHAIN": chain,
        "START": start,
        "END": end,
        "PARTITION_START": start,
        "PARTITION_END": end,
    }


def chain_dataset_pairs(
    chains: Sequence[str],
    datasets: Sequence[str],
) -> List[Tuple[str, str]]:
    return [(c, d) for c in chains for d in datasets]
