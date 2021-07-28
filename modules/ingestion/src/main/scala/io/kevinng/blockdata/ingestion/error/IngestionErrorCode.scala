package io.kevinng.blockdata.ingestion.error

/**
  * Stable, low-cardinality codes for ingestion fault aggregation in dashboards and
  * PagerDuty. The string value is the canonical log field `error_code=...`.
  */
sealed abstract class IngestionErrorCode(val value: String) {
  def nameForMetrics: String = value.replace('-', '_')
}

object IngestionErrorCode {
  case object ParseInvalidJson extends IngestionErrorCode("E_PARSE_INVALID_JSON")
  case object ParseMissingField extends IngestionErrorCode("E_PARSE_MISSING_FIELD")
  case object EnvelopeVersionMismatch extends IngestionErrorCode("E_ENVELOPE_VERSION")
  case object BlockTimestampOrder extends IngestionErrorCode("E_BLOCK_TIMESTAMP_ORDER")
  case object S3PathTooLong extends IngestionErrorCode("E_S3_PATH_TOO_LONG")
  case object S3WriteThrottled extends IngestionErrorCode("E_S3_THROTTLED")
  case object S3ServerError extends IngestionErrorCode("E_S3_5XX")
  case object GlueThrottled extends IngestionErrorCode("E_GLUE_THROTTLED")
  case object DeadLetterWriteFailed extends IngestionErrorCode("E_DLQ_WRITE_FAILED")
  case object CommitOffsetConflict extends IngestionErrorCode("E_OFFSET_CONFLICT")
  case object BatchEmptyAfterFilter extends IngestionErrorCode("E_BATCH_EMPTY_FILTER")
  case object SchemaEvolutionBlock extends IngestionErrorCode("E_SCHEMA_NOT_READY")
  case object GenericUnexpected extends IngestionErrorCode("E_UNEXPECTED")

  val all: List[IngestionErrorCode] = List(
    ParseInvalidJson,
    ParseMissingField,
    EnvelopeVersionMismatch,
    BlockTimestampOrder,
    S3PathTooLong,
    S3WriteThrottled,
    S3ServerError,
    GlueThrottled,
    DeadLetterWriteFailed,
    CommitOffsetConflict,
    BatchEmptyAfterFilter,
    SchemaEvolutionBlock,
    GenericUnexpected
  )

  def fromThrowable(
      t: Throwable,
      default: IngestionErrorCode = GenericUnexpected
  ): IngestionErrorCode = {
    val m = t.getMessage match {
      case null => ""
      case s => s.toLowerCase
    }
    if (m.contains("throttl") || m.contains("slow down")) S3WriteThrottled
    else if (m.contains("glue")) GlueThrottled
    else if (m.contains("5xx") || m.contains("internal error")) S3ServerError
    else if (m.contains("json") || m.contains("parse")) ParseInvalidJson
    else default
  }
}

/** Bundles an error code with a free-form, non-indexed message for log lines. */
final case class IngestionStructuredError(
    code: IngestionErrorCode,
    message: String,
    topic: String,
    partition: Int
) {
  def asLogLine: String =
    s"ingestionError code=${code.value} topic=$topic partition=$partition msg=$message"
}
