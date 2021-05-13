package io.kevinng.blockdata.spark.jobs

import org.apache.spark.sql.SparkSession
import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.logging.{JobLogger, RunContext, StartupReporter}
import com.typesafe.config.ConfigFactory

trait SparkJob {
  def jobName: String

  def run(spark: SparkSession, args: JobArgs): Unit

  protected def runContext(args: JobArgs): RunContext =
    RunContext(
      jobName = jobName,
      chain = args.chain,
      dataset = args.dataset,
      startDate = args.startDate,
      endDate = args.endDate,
      partitionFilter = args.partitionFilter,
      datasetFilter = args.datasetFilter
    )

  protected def withSparkSession[T](body: SparkSession => T): T = {
    val config = ConfigFactory.load().getConfig("platform.spark")
    StartupReporter.emit(AppConfig.load(), jobName)
    val spark = SparkSession
      .builder()
      .appName(jobName)
      .master(config.getString("local-master"))
      .config("spark.sql.shuffle.partitions", config.getInt("shuffle-partitions"))
      .config("spark.default.parallelism", config.getInt("default-parallelism"))
      .getOrCreate()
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
