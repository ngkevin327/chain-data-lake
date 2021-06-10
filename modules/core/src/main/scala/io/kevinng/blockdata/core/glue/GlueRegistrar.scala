package io.kevinng.blockdata.core.glue

object GlueRegistrar {
  def register(definition: GlueTableDefinition): String = {
    val props = if (definition.tableProperties.isEmpty) ""
    else
      s" properties=${definition.tableProperties.toSeq
          .sortBy(_._1)
          .map { case (k, v) => s"$k=$v" }
          .mkString("[", ", ", "]")}"
    s"${definition.database}.${definition.tableName}@${definition.location}$props"
  }

  def register(plan: GlueWritePlan): Option[String] =
    if (plan.enabled && plan.hasPartitionData) Some(register(plan.definition)) else None
}
