package io.kevinng.blockdata.core.glue

final case class GlueWritePlan(
  definition: GlueTableDefinition,
  enabled: Boolean,
  hasPartitionData: Boolean = true
)
