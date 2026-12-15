# Generate

@:api(cats.parse.phc.Phc) values can be created from their constituent parts, with String interpolators available for the parts.

```scala mdoc:to-string
import cats.parse.phc.Phc
import cats.parse.phc.syntax.*

val phc = Phc(
  id"argon2id",
  Some(version"19"),
  params"m=65536,t=2,p=1",
  salt"gZiV/M1gPc22ElAH/Jh1Hw",
  hash"CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno"
)

phc.show
```
