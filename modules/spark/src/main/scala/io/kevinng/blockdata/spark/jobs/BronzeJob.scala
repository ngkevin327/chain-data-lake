package io.kevinng.blockdata.spark.jobs

object BronzeJob extends SparkJob {
  override val jobName: String = "bronze-job"

  def main(args: Array[String]): Unit = {
    val parsed = JobArgs.parse(args)
    withSparkSession { spark =>
      run(spark, parsed)
    }
  }

  override def run(spark: org.apache.spark.sql.SparkSession, args: JobArgs): Unit = {
    spark.sparkContext.setJobDescription(s"bronze:${args.chain}:${args.dataset}")
    spark.emptyDataFrame
  }
}
