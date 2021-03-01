package io.kevinng.blockdata.core.aws

object RetryExecutor {
  def withRetry[T](policy: RetryPolicy = RetryPolicy.default)(op: => T): T = {
    var attempt = 1
    var lastError: Option[Throwable] = None
    while (attempt <= policy.maxAttempts) {
      try return op
      catch {
        case error: Throwable =>
          lastError = Some(error)
          attempt += 1
      }
    }
    throw lastError.getOrElse(new IllegalStateException("retry failed without error"))
  }
}
