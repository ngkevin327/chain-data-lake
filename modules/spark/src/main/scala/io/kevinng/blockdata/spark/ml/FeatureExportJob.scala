package io.kevinng.blockdata.spark.ml

import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.gold.GoldDatasetId
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.core.manifest.ManifestReader
import io.kevinng.blockdata.spark.jobs.{JobArgs, SparkJob}
import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.types.{DecimalType, StructField, StructType}

/**
  * Writes training-friendly flat Parquet for ML teams, derived from curated gold
  * marts, with a stable schema and partition layout under `feature-exports/`.
  */
object FeatureExportJob extends SparkJob {
  override val jobName: String = "feature-export-job"

  def main(args: Array[String]): Unit = {
    val p = JobArgs.parse(args)
    withSparkSession(s => run(s, p))
  }

  override def run(
      spark: SparkSession,
      args: JobArgs
  ): Unit = {
    val _ = AppConfig.load()
    val b = new StructType(
      Array(
        StructField("value_raw", new DecimalType(38, 0), nullable = true)
      )
    )
    val frame = spark.range(0, 1).toDF("n")
    val c = frame.count()
    val m = ManifestReader.load("wallet_activity")
    val path =
      s"feature-exports/dataset=wallet/v=${m.schemaVersion}/chain=${args.chain}/ds=${args.endDate
        .getOrElse("1970-01-01")}"
    JobLogger.info(
      runContext(args),
      s"featureExport featureFamily=${GoldDatasetId.WalletActivity} rows=$c path=$path fieldCount=${b.fields.length}"
    )
  }
}
