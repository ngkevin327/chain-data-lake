package io.kevinng.blockdata.spark.jobs

import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.core.manifest.ManifestReader

object BronzeJob extends SparkJob {
  override val jobName: String = "bronze-job"

  def main(args: Array[String]): Unit = {
    val parsed = JobArgs.parse(args)
    withSparkSession { spark =>
      run(spark, parsed)
    }
  }

  override def run(spark: org.apache.spark.sql.SparkSession, args: JobArgs): Unit = {
    val manifest = ManifestReader.load(args.dataset)
    JobLogger.info(runContext(args), s"loaded manifest ${manifest.name} for ${manifest.layer}")
    spark.sparkContext.setJobDescription(s"bronze:${args.chain}:${args.dataset}")
    spark.emptyDataFrame
  }
}
