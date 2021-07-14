package io.kevinng.blockdata.core.replay

/**
  * Stable string identifiers for replay Airflow dags and Spark application names so
  * operators can correlate a manual replay with driver logs, S3 run summaries, and
  * backfill manifest lines without ad hoc naming.
  */
object ReplayDagNaming {
  val AirflowDagId: String = "replay_targeted_chain_dataset_window"

  def taskId(
      stage: String,
      chain: String
  ): String =
    s"replay_${sanitize(stage)}_${sanitize(chain)}"

  def sparkAppName(
      jobBase: String,
      chain: String,
      startDs: String,
      endDs: String
  ): String = {
    val a = startDs.replaceAll("[^0-9-]", "")
    val b = endDs.replaceAll("[^0-9-]", "")
    s"$jobBase--${sanitize(chain)}--$a--$b"
  }

  def s3RunPrefix(
      replayId: String,
      chain: String
  ): String = {
    val r = replayId.replaceAll("[^a-zA-Z0-9_-]", "_")
    s"replay_runs/chain=$chain/run_id=$r"
  }

  def manifestLogLineLabel(
      dagId: String,
      taskAttempt: String
  ): String =
    s"airflow:$dagId@$taskAttempt"

  private def sanitize(
      s: String
  ): String =
    s.toLowerCase.replaceAll("[^a-z0-9]+", "-").stripPrefix("-").stripSuffix("-")
}
