ThisBuild / organization := "io.kevinng.blockdata"
ThisBuild / scalaVersion := "2.12.13"
ThisBuild / version := "0.1.0-SNAPSHOT"

lazy val commonSettings = Seq(
  scalacOptions ++= Seq(
    "-deprecation",
    "-feature",
    "-unchecked",
    "-encoding",
    "utf8"
  )
)

lazy val root = (project in file("."))
  .aggregate(core, ingestion, processing)
  .settings(
    commonSettings,
    name := "blockchain-data-platform",
    publish / skip := true
  )

lazy val core = (project in file("modules/core"))
  .settings(
    commonSettings,
    name := "core",
    libraryDependencies ++= Seq(
      "com.typesafe" % "config" % "1.4.1"
    )
  )

lazy val ingestion = (project in file("modules/ingestion"))
  .dependsOn(core)
  .settings(
    commonSettings,
    name := "ingestion"
  )

lazy val processing = (project in file("modules/processing"))
  .dependsOn(core)
  .settings(
    commonSettings,
    name := "processing"
  )
