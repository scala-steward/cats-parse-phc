# Parse

Use `Phc.parse` on a PHC string to parse its contents into a @:api(cats.parse.phc.Phc).

```scala mdoc:to-string
import cats.parse.phc.Phc

Phc.parse("$argon2id$v=19$m=65536,t=2,p=1$gZiV/M1gPc22ElAH/Jh1Hw$CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno")
```

Failures are returned as a @:api(cats.parse.phc.PhcException), with a message that leaves out salts and hashes, so that it can be logged. Parse failures are a `ParseError`, with the cats-parse error available.

```scala mdoc:to-string
Phc.parse("$Argon2id$v=19$m=65536,t=2,p=1$gZiV/M1gPc22ElAH/Jh1Hw$CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno")
```

There is a `phc` String interpolator for compile-time parsing, where `$` is written as `$$`.

```scala mdoc:to-string
import cats.parse.phc.syntax.*

phc"$$argon2id$$v=19$$m=65536,t=2,p=1$$gZiV/M1gPc22ElAH/Jh1Hw$$CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno"
```
