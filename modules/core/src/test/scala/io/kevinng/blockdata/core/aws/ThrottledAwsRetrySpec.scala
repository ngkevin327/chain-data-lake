package io.kevinng.blockdata.core.aws

import com.typesafe.config.ConfigFactory

object ThrottledAwsRetrySpec {
  def main(args: Array[String]): Unit = {
    val c = ConfigFactory.parseString("""a {
  max-attempts = 5
  base-backoff-ms = 100
  max-backoff-ms = 2000
  cap-total-wait-ms = 30000
}""")
    val s = ThrottledAwsRetry.fromConfig(c.getConfig("a"))
    assert(ThrottledAwsRetry.backoffMillis(1, s) >= 0L)
    assert(
      ThrottledAwsRetry.shouldAbortStorm(attemptsSoFar = 100, s, totalWaitMs = 0L)
    )
    ThrottledAwsRetry.sleepSafe(1L)
  }
}
