package io.kevinng.blockdata.core.config

sealed trait RuntimeEnvironment {
  def name: String
}

object RuntimeEnvironment {
  case object Local extends RuntimeEnvironment {
    override val name: String = "local"
  }

  case object Development extends RuntimeEnvironment {
    override val name: String = "development"
  }

  case object Production extends RuntimeEnvironment {
    override val name: String = "production"
  }

  def fromString(value: String): RuntimeEnvironment =
    value.trim.toLowerCase match {
      case Local.name       => Local
      case Development.name => Development
      case Production.name  => Production
      case other =>
        throw new IllegalArgumentException(s"Unsupported runtime environment: $other")
    }
}
