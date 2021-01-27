package io.kevinng.blockdata.spark.jobs

import io.kevinng.blockdata.core.aws.{AwsSettings, DatasetPathBuilder, S3PathLocator}
import io.kevinng.blockdata.core.config.AppConfig
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.core.manifest.ManifestReader

object SilverJob extends SparkJob {
  override val jobName: String = "silver-job"

  def main(args: Array[String]): Unit = {
    val parsed = JobArgs.parse(args)
    withSparkSession { spark =>
      JobLogger.info(runContext(parsed), "starting silver job")
      run(spark, parsed)
    }
  }

  override def run(spark: org.apache.spark.sql.SparkSession, args: JobArgs): Unit = {
    val manifest = ManifestReader.load(args.dataset)
    val config = AppConfig.load()
    val locator = S3PathLocator(config.storage, AwsSettings.fromConfig(config))
    val outputPath = DatasetPathBuilder.silverDatasetRoot(locator, args.chain, manifest.name)
    JobLogger.info(runContext(args), s"loaded manifest ${manifest.name} for ${manifest.layer}")
    JobLogger.info(runContext(args), s"silver output path $outputPath")
    spark.sparkContext.setJobDescription(s"silver:${args.chain}:${args.dataset}")
    spark.emptyDataFrame
  }
}
