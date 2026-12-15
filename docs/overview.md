# Overview

Library for parsing and generating password hashes as [PHC strings](https://c2sp.org/phc-strings) for [Scala](https://www.scala-lang.org), [Scala.js](https://www.scala-js.org) and [Scala Native](https://scala-native.org).

- Supports [parsing](parse.md) PHC strings at runtime, and at compile-time with String interpolators.
- Supports [generating](generate.md) PHC strings from their parts, with String interpolators for the parts.
- Validates each part of PHC strings, both when parsing and when generating.
- Converts [bcrypt](hashes/bcrypt.md) hashes to and from PHC strings, following [`@phc/bcrypt`](https://github.com/simonepri/phc-bcrypt).
- Based on the [cats-parse](https://github.com/typelevel/cats-parse), [literally](https://github.com/typelevel/literally) and [scodec-bits](https://github.com/scodec/scodec-bits) libraries.

Documentation is kept up-to-date, currently documenting v@VERSION@ on Scala @SCALA_DOCS_VERSION@.

## Getting Started

To get started with [sbt](https://scala-sbt.org), add the following line to your `build.sbt` file.

```scala
libraryDependencies += "@ORGANIZATION@" %% "cats-parse-phc" % "@VERSION@"
```

Published for Scala @SCALA_PUBLISH_VERSIONS@, Scala.js @SCALA_JS_MAJOR_MINOR_VERSION@ and Scala Native @SCALA_NATIVE_MAJOR_MINOR_VERSION@.

For changes between versions, please refer to the [release notes](https://github.com/vlovgr/cats-parse-phc/releases).

For Scala.js or Scala Native, replace the `%%` with `%%%` above.

## Dependencies

Refer to the table below for dependencies and version support.

| Module           | Dependencies                                                                                      | Scala                          |
| ---------------- | ------------------------------------------------------------------------------------------------- | ------------------------------ |
| `cats-parse-phc` | cats-parse @CATS_PARSE_VERSION@, literally @LITERALLY_VERSION@, scodec-bits @SCODEC_BITS_VERSION@ | Scala @SCALA_PUBLISH_VERSIONS@ |

For Scala.js and Scala Native version support, refer to the following table.

| Module           | Scala.js                                                                 | Scala Native                                                                     |
| ---------------- | ------------------------------------------------------------------------ | -------------------------------------------------------------------------------- |
| `cats-parse-phc` | Scala.js @SCALA_JS_MAJOR_MINOR_VERSION@ (Scala @SCALA_PUBLISH_VERSIONS@) | Scala Native @SCALA_NATIVE_MAJOR_MINOR_VERSION@ (Scala @SCALA_PUBLISH_VERSIONS@) |

## Specifications

Refer to the table below for specifications relevant to the library.

| Specification                                                                | Description                                  |
| ---------------------------------------------------------------------------- | -------------------------------------------- |
| [PHC Strings](https://c2sp.org/phc-strings)                                  | String format for password hashes (C2SP)     |
| [`@phc/bcrypt`](https://github.com/simonepri/phc-bcrypt)                     | Bcrypt hashes as PHC strings                 |
| [RFC 4648, Section 4](https://www.rfc-editor.org/rfc/rfc4648.html#section-4) | Base64 encoding, used by PHC without padding |

## Compatibility

Backwards binary-compatibility for the library is guaranteed between minor and patch versions.

Version `@MAJOR_VERSION@.a.b` is backwards binary-compatible with `@MAJOR_VERSION@.c.d` for any `a.b > c.d`.

Note binary-compatibility is not guaranteed between milestone releases.

## Signatures

Stable release artifacts are signed with the [`6CF5 DBAE E70B BD11`](https://keys.openpgp.org/search?q=8F3F58E7A5418662BBAA01256CF5DBAEE70BBD11) key.

## Snapshots

To use the latest snapshot release, add the following lines to your `build.sbt` file.

```scala
resolvers += Resolver.sonatypeCentralSnapshots

libraryDependencies += "@ORGANIZATION@" %% "cats-parse-phc" % "@SNAPSHOT_VERSION@"
```

## Participation

Everyone is expected to follow the [Typelevel Code of Conduct](https://typelevel.org/code-of-conduct/) as described [here](https://github.com/vlovgr/cats-parse-phc/blob/main/.github/CODE_OF_CONDUCT.md).

## License

The library is distributed under the [Apache License, Version 2.0](https://github.com/vlovgr/cats-parse-phc/blob/main/license.txt).

Created by [Viktor Rudebeck](https://github.com/vlovgr) at [Magine Pro](https://github.com/maginepro) and independently maintained since 2026.
