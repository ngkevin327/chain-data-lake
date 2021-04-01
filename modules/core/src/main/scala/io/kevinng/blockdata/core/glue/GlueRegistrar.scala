package io.kevinng.blockdata.core.glue

object GlueRegistrar {
  def register(definition: GlueTableDefinition): String =
    s"${definition.database}.${definition.tableName}@${definition.location}"

  def register(plan: GlueWritePlan): Option[String] =
    if (plan.enabled) Some(register(plan.definition)) else None
}
