ThisBuild / organization := "io.kevinng.dataplatform"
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
  .aggregate(core, ingestion, sparkJobs)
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

lazy val sparkJobs = (project in file("modules/spark"))
  .dependsOn(core)
  .settings(
    commonSettings,
    name := "spark-jobs",
    libraryDependencies ++= Seq(
      "org.apache.spark" %% "spark-sql" % "3.1.2" % Provided
    )
  )

lazy val assembly = taskKey[Unit]("Assembles distributable job artifacts")

root.settings(
  assembly := {
    streams.value.log.info("Assembly placeholder for ingestion and spark jobs")
  )
)
