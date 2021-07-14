package io.kevinng.blockdata.core.replay

object ReplayDagNamingSpec {
  def main(args: Array[String]): Unit = {
    val t = ReplayDagNaming.taskId("bronze", "ethereum")
    assert(t.startsWith("replay_"))
    val a = ReplayDagNaming.sparkAppName("blockdata-bronze", "bsc", "2021-07-01", "2021-07-02")
    assert(a.contains("bsc"))
    val p = ReplayDagNaming.s3RunPrefix("r1", "ethereum")
    assert(p.contains("run_id="))
  }
}
