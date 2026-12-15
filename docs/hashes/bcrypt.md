# Bcrypt

[Bcrypt](https://en.wikipedia.org/wiki/Bcrypt) hashes can be parsed into a @:api(cats.parse.phc.Bcrypt), and converted to and from PHC strings.

```scala mdoc:to-string
import cats.parse.phc.Bcrypt

val bcrypt = Bcrypt.parse("$2b$10$69SrwAoAUNC5F.gtLEvrNON6VQ5EX89vNqLEqU655Oy9PeT/HRM/a")

val phc = bcrypt.flatMap(_.toPhc)

phc.map(_.show)

phc.flatMap(Bcrypt.fromPhc) == bcrypt
```

PHC versions follow [`@phc/bcrypt`](https://github.com/simonepri/phc-bcrypt), where 97 and 98 are the character codes of `a` and `b`. Versions 2a and 2b convert losslessly, while 2y (the same algorithm as 2b) converts to 98 and back as 2b. Versions 2 and 2x cannot be converted to PHC strings, and a missing PHC version is read as 2a, like `@phc/bcrypt`.

There is a `bcrypt` String interpolator for compile-time parsing, where `$` is written as `$$`.

```scala mdoc:to-string
import cats.parse.phc.syntax.*

bcrypt"$$2a$$12$$FoNsj8vKI9vE1/ijbIoe6evjenGlzFMTv3maAc2wtCc8Jhf.GmRkW"
```
