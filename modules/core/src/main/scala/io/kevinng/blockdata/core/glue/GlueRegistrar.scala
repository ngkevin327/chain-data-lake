package io.kevinng.blockdata.core.glue

object GlueRegistrar {
  def register(definition: GlueTableDefinition): String =
    s"${definition.database}.${definition.tableName}@${definition.location}"
}
