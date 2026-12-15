{%
  laika.firstHeaderAsTitle = false
  laika.template = "/helium/templates/landing.template.html"
%}

[![GitHub Actions](https://img.shields.io/github/actions/workflow/status/vlovgr/cats-parse-phc/ci.yml?branch=main)](https://github.com/vlovgr/cats-parse-phc/actions)
[![Version](https://img.shields.io/maven-central/v/se.vlovgr/cats-parse-phc_3?label=version&color=orange)](https://index.scala-lang.org/vlovgr/cats-parse-phc)

Parsers for password hashes as [PHC strings](https://c2sp.org/phc-strings) using the [cats-parse](https://github.com/typelevel/cats-parse) library.

Project is under active development. Feedback and contributions welcome.

### Getting Started

To get started with [sbt](https://scala-sbt.org), add the following line to your `build.sbt` file.

```scala
libraryDependencies += "@ORGANIZATION@" %% "cats-parse-phc" % "@VERSION@"
```

Published for Scala @SCALA_PUBLISH_VERSIONS@, [Scala.js](https://www.scala-js.org) @SCALA_JS_MAJOR_MINOR_VERSION@ and [Scala Native](https://scala-native.org) @SCALA_NATIVE_MAJOR_MINOR_VERSION@.

For changes between versions, please refer to the [release notes](https://github.com/vlovgr/cats-parse-phc/releases).
