package io.kevinng.blockdata.spark.jobs

import org.apache.spark.sql.SparkSession
import io.kevinng.blockdata.core.logging.{JobLogger, RunContext}

trait SparkJob {
  def jobName: String

  def run(spark: SparkSession, args: JobArgs): Unit

  protected def runContext(args: JobArgs): RunContext =
    RunContext(
      jobName = jobName,
      chain = args.chain,
      dataset = args.dataset,
      startDate = args.startDate,
      endDate = args.endDate
    )

  protected def withSparkSession[T](body: SparkSession => T): T = {
    val spark = SparkSession.builder().appName(jobName).getOrCreate()
    try body(spark)
    finally {
      JobLogger.info(
        RunContext(jobName, "system", "spark-session", None, None),
        "stopping spark session"
      )
      spark.stop()
    }
  }
}
