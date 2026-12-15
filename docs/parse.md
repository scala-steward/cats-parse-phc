# Parse

Use `Phc.parse` on a PHC string to parse its contents into a @:api(cats.parse.phc.Phc).

```scala mdoc:to-string
import cats.parse.phc.Phc

Phc.parse("$argon2id$v=19$m=65536,t=2,p=1$gZiV/M1gPc22ElAH/Jh1Hw$CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno")
```

There is a `phc` String interpolator for compile-time parsing, where `$` is written as `$$`.

```scala mdoc:to-string
import cats.parse.phc.syntax.*

phc"$$argon2id$$v=19$$m=65536,t=2,p=1$$gZiV/M1gPc22ElAH/Jh1Hw$$CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno"
```
