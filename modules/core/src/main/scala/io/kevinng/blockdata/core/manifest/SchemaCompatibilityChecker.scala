package io.kevinng.blockdata.core.manifest

/**
  * Fails a PR or release when a manifest changes an incompatible way without a
  * [[DatasetManifest.schemaVersion]] or integer `version` bump.
  */
object SchemaCompatibilityChecker {
  def isCompatible(
      previous: Option[DatasetManifest],
      current: DatasetManifest
  ): Either[String, Unit] = previous match {
    case None => Right(())
    case Some(p) if p.name != current.name =>
      Left("dataset name must not change in-place; add a new manifest")
    case Some(p) if p.schemaVersion == current.schemaVersion && p.version == current.version =>
      Right(())
    case Some(p) if p.schemaVersion != current.schemaVersion && current.version >= p.version =>
      Right(())
    case Some(p) if p.schemaVersion != current.schemaVersion && current.version < p.version =>
      Left("schema change requires manifest version >= previous")
    case _ =>
      Left("incompatible schema transition; bump version and schema-version together")
  }
}
