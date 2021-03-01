package io.kevinng.blockdata.core.aws

final case class RetryPolicy(
  maxAttempts: Int,
  backoffMillis: Long
)

object RetryPolicy {
  val default: RetryPolicy = RetryPolicy(maxAttempts = 3, backoffMillis = 500L)
}
