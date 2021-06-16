package io.kevinng.blockdata.core.athena

object AthenaDdlGenerator {
  def createTable(definition: AthenaTableDefinition): String =
    DdlTextTemplate.createExternalTableSql(definition)
}
