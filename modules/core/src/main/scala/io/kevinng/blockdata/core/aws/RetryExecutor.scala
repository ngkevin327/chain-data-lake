package io.kevinng.blockdata.core.aws

object RetryExecutor {
  def withRetry[T](policy: RetryPolicy = RetryPolicy.default)(op: => T): T = {
    var attempt = 1
    var lastError: Option[Throwable] = None
    var totalWait = 0L
    while (attempt <= policy.maxAttempts) {
      try return op
      catch {
        case error: Throwable =>
          lastError = Some(error)
          policy.throttleSettings.foreach { s =>
            if (ThrottledAwsRetry.shouldAbortStorm(attempt, s, totalWait)) {
              attempt = policy.maxAttempts
            } else {
              val sleep = ThrottledAwsRetry.backoffMillis(attempt, s)
              totalWait += sleep
              ThrottledAwsRetry.sleepSafe(sleep)
            }
          }
          attempt += 1
      }
    }
    throw lastError.getOrElse(new IllegalStateException("retry failed without error"))
  }
}
