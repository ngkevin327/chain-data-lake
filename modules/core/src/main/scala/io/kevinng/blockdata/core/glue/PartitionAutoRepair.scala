package io.kevinng.blockdata.core.glue

import io.kevinng.blockdata.core.glue.GlueTableDefinition
import io.kevinng.blockdata.core.logging.JobLogger
import io.kevinng.blockdata.core.logging.RunContext

/**
  * After large historical replays, new partitions may exist in S3 before Glue
  * lists them. This module formats `MSCK REPAIR` style actions for the ops
  * wrapper; it does not call AWS from unit tests in this repository snapshot.
  */
object PartitionAutoRepair {
  def afterReplay(
      table: String,
      database: String,
      changedPrefixes: List[String]
  ): String = {
    val p = changedPrefixes.sorted.mkString(",")
    s"POST_REPLAY_REPAIR table=$database.$table prefixes=[$p]"
  }

  def shouldScheduleRepair(
      lastRepairMs: Long,
      minIntervalMs: Long,
      nowMs: Long
  ): Boolean =
    nowMs - lastRepairMs >= minIntervalMs

  def buildRepairPlan(
      defn: GlueTableDefinition,
      partitions: List[String]
  ): String = {
    val pk = defn.partitionKeys.mkString(",")
    val parts = partitions.mkString(",")
    s"REPAIR ${defn.database}.${defn.tableName} partitionKeys=($pk) add=$parts"
  }

  def logPlan(
      ctx: RunContext,
      plan: String
  ): Unit =
    JobLogger.info(ctx, s"partitionAutoRepair $plan")

  /** Human-readable one-liner for replay run sidecars; keeps Glue paths out of JSON. */
  def shortSummary(
      table: String,
      changedPrefixes: List[String]
  ): String = {
    val p = if (changedPrefixes.isEmpty) "none" else changedPrefixes.sorted.mkString(":", "", "")
    s"autoRepair table=$table prefixes=$p"
  }
}
