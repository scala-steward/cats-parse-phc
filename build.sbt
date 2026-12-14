val catsParseVersion = "1.1.0"
val catsVersion = "2.13.0"
val literallyVersion = "1.2.0"
val scala213Version = "2.13.18"
val scala3Version = "3.3.9"
val scodecBitsVersion = "1.2.5"
val weaverVersion = "0.13.2"

inThisBuild(
  Seq(
    crossScalaVersions := Seq(scala213Version, scala3Version),
    developers := List(tlGitHubDev("vlovgr", "Viktor Rudebeck")),
    githubWorkflowJavaVersions := Seq(JavaSpec.temurin("17")),
    githubWorkflowTargetBranches := Seq("**"),
    licenses := Seq(License.Apache2),
    organization := "se.vlovgr",
    organizationName := "Viktor Rudebeck",
    scalaVersion := scala3Version,
    semanticdbEnabled := true,
    semanticdbVersion := scalafixSemanticdb.revision,
    startYear := Some(2026),
    tlBaseVersion := "3.0",
    tlCiHeaderCheck := true,
    tlCiScalafixCheck := true,
    tlCiScalafmtCheck := true,
    tlFatalWarnings := true,
    tlJdkRelease := Some(8),
    versionScheme := Some("early-semver")
  )
)

lazy val root = tlCrossRootProject
  .aggregate(core, tests)

lazy val core = crossProject(JVMPlatform, JSPlatform, NativePlatform)
  .in(file("modules/core"))
  .settings(headerSettings)
  .settings(
    name := "cats-parse-phc",
    libraryDependencies ++= Seq(
      "org.scodec" %%% "scodec-bits" % scodecBitsVersion,
      "org.typelevel" %%% "cats-core" % catsVersion,
      "org.typelevel" %%% "cats-kernel" % catsVersion,
      "org.typelevel" %%% "cats-parse" % catsParseVersion,
      "org.typelevel" %%% "literally" % literallyVersion
    )
  )

lazy val tests = crossProject(JVMPlatform, JSPlatform, NativePlatform)
  .in(file("tests"))
  .enablePlugins(NoPublishPlugin)
  .dependsOn(core)
  .settings(headerSettings)
  .settings(
    name := "cats-parse-phc-tests",
    libraryDependencies ++= Seq(
      "org.typelevel" %%% "weaver-cats" % weaverVersion % Test,
      "org.typelevel" %%% "weaver-scalacheck" % weaverVersion % Test
    )
  )

lazy val headerSettings = Seq(
  headerLicense := Some(
    HeaderLicense.Custom(
      "Copyright 2026 Magine Pro\n" +
        HeaderLicense.ALv2("2026", "Viktor Rudebeck", HeaderLicenseStyle.Detailed).text
    )
  )
)
