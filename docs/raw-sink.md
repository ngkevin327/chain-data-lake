# Raw S3 Sink

The raw sink writer computes hourly partitioned S3 paths for raw batches.

Current behavior:

- derive a raw dataset root from the shared S3 path locator
- append an hourly partition path in UTC
- serialize the batch as newline-delimited envelope records
- return a sink result with the destination path and byte count
