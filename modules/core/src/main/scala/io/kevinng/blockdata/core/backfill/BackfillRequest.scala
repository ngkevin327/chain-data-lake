package io.kevinng.blockdata.core.backfill

import java.time.LocalDate

final case class BackfillRequest(
    chain: String,
    dataset: String,
    fromInclusive: LocalDate,
    toInclusive: LocalDate,
    maxPartitionsPerRun: Int = 32
) {
  require(!toInclusive.isBefore(fromInclusive), "backfill toInclusive must be >= fromInclusive")
}

/** Single executable slice after incremental splitting. */
final case class BackfillChunk(
    request: BackfillRequest,
    sliceFrom: LocalDate,
    sliceToInclusive: LocalDate,
    index: Int,
    total: Int
)
