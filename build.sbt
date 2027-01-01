scalaVersion := "3.10.1"

lazy val root = rootProject
  .settings(
    name := "Openslides STV Bridge",
    idePackagePrefix := Some("de.finn_wilken.voteexporter"),
    libraryDependencies ++= Seq(
      "com.softwaremill.sttp.client4" %% "core" % "4.2.0",
      "io.circe" %% "circe-core" % "0.14.17",
      "io.circe" %% "circe-parser" % "0.14.17",
      "com.github.pureconfig" %% "pureconfig-core" % "0.17.12",
      "org.jline" % "jline-terminal" % "4.7.1",
      "org.jline" % "jline-reader" % "4.7.1",
      "org.jline" % "jline-prompt" % "4.7.1",
      "org.scalatest" %% "scalatest" % "3.2.20" % Test
    )
  )
