/*
 * Copyright 2026 Magine Pro
 * Copyright 2026 Viktor Rudebeck
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cats.parse.phc

import cats.Hash
import cats.Show
import cats.parse.phc.syntax.*
import weaver.Expectations
import weaver.FunSuite

object BcryptSuite extends FunSuite {
  test("Bcrypt.roundtrip") {
    roundtrips(
      "$2a$06$DCq7YPn5Rq63x1Lad4cll.TV4S6ytwfsfvkgY8jIucDrjc8deX1s.",
      "$2a$12$R9h/cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss7KIUgO2t0jWMUW",
      "$2a$12$FoNsj8vKI9vE1/ijbIoe6evjenGlzFMTv3maAc2wtCc8Jhf.GmRkW",
      "$2b$10$TVMlLRCz/GPNNkhT.Dg.dunramVbhYMErUMFQ43avBdceOL9CZDsK",
      "$2b$10$69SrwAoAUNC5F.gtLEvrNON6VQ5EX89vNqLEqU655Oy9PeT/HRM/a"
    )
  }

  test("Bcrypt.syntax") {
    expect.same(
      Right(
        bcrypt"$$2a$$12$$FoNsj8vKI9vE1/ijbIoe6evjenGlzFMTv3maAc2wtCc8Jhf.GmRkW"
      ),
      Bcrypt.parse(
        "$2a$12$FoNsj8vKI9vE1/ijbIoe6evjenGlzFMTv3maAc2wtCc8Jhf.GmRkW"
      )
    )
  }

  test("Bcrypt.parse.cost") {
    forEach(
      List(
        "$2b$6$DCq7YPn5Rq63x1Lad4cll.TV4S6ytwfsfvkgY8jIucDrjc8deX1s.",
        "$2b$006$DCq7YPn5Rq63x1Lad4cll.TV4S6ytwfsfvkgY8jIucDrjc8deX1s.",
        "$2b$0010$DCq7YPn5Rq63x1Lad4cll.TV4S6ytwfsfvkgY8jIucDrjc8deX1s."
      )
    )(bcrypt => expect(Bcrypt.parse(bcrypt).isLeft))
  }

  test("Bcrypt.parse.invalid") {
    forEach(
      List(
        "$2c$06$DCq7YPn5Rq63x1Lad4cll.TV4S6ytwfsfvkgY8jIucDrjc8deX1s.",
        "$2B$06$DCq7YPn5Rq63x1Lad4cll.TV4S6ytwfsfvkgY8jIucDrjc8deX1s.",
        "$2a$06$DCq7YPn5Rq63x1Lad4cllTV4S6ytwfsfvkgY8jIucDrjc8deX1s.",
        "$2a$06$DCq7YPn5Rq63x1Lad4cl+.TV4S6ytwfsfvkgY8jIucDrjc8deX1s.",
        "$2a$06$DCq7YPn5Rq63x1Lad4cll.$TV4S6ytwfsfvkgY8jIucDrjc8deX1s.",
        "$2a$06$DCq7YPn5Rq63x1Lad4cll.TV4S6ytwfsfvkgY8jIucDrjc8deX1s.x"
      )
    )(bcrypt => expect(Bcrypt.parse(bcrypt).isLeft))
  }

  test("Bcrypt.toPhc.cost") {
    expect.same(
      Right(Some(param"r=6")),
      Bcrypt
        .parse("$2a$06$DCq7YPn5Rq63x1Lad4cll.TV4S6ytwfsfvkgY8jIucDrjc8deX1s.")
        .flatMap(_.toPhc)
        .map(_.param("r"))
    )
  }

  test("Bcrypt.toPhc.version") {
    val rest = "$06$DCq7YPn5Rq63x1Lad4cll.TV4S6ytwfsfvkgY8jIucDrjc8deX1s."
    expect(Bcrypt.parse("$2" + rest).flatMap(_.toPhc).isLeft) &&
    expect(Bcrypt.parse("$2x" + rest).flatMap(_.toPhc).isLeft) &&
    expect.same(
      Right("$2b" + rest),
      Bcrypt.parse("$2y" + rest).flatMap(_.toPhc).flatMap(Bcrypt.fromPhc).map(_.show)
    )
  }

  test("Bcrypt.fromPhc.defaultVersion") {
    expect.same(
      Right("$2a$10$69SrwAoAUNC5F.gtLEvrNON6VQ5EX89vNqLEqU655Oy9PeT/HRM/a"),
      Bcrypt.fromPhc(phc"$$bcrypt$$r=10$$8/UtyCqCWPE7HAivNGxtPQ$$P8XS7GZ+/xPsNGsW877Q0/RgVBJTOBc").map(_.show)
    )
  }

  test("Bcrypt.fromPhc.errors") {
    forEach(
      List(
        phc"$$argon2id$$v=98$$r=10$$8/UtyCqCWPE7HAivNGxtPQ$$P8XS7GZ+/xPsNGsW877Q0/RgVBJTOBc" ->
          "the id [argon2id] was rejected, expected [bcrypt]",
        phc"$$bcrypt$$v=98$$8/UtyCqCWPE7HAivNGxtPQ$$P8XS7GZ+/xPsNGsW877Q0/RgVBJTOBc" ->
          "the param [r] is missing",
        phc"$$bcrypt$$v=98$$r=10" ->
          "the salt is missing",
        phc"$$bcrypt$$v=98$$r=10$$8/UtyCqCWPE7HAivNGxtPQ" ->
          "the hash is missing"
      )
    ) { case (phc, message) => expect.same(Left(message), Bcrypt.fromPhc(phc).left.map(_.message)) }
  }

  test("BcryptVersion.toPhc") {
    expect(BcryptVersion.`2`.toPhc.isLeft) &&
    expect(BcryptVersion.`2x`.toPhc.isLeft) &&
    expect.same(Right("97"), BcryptVersion.`2a`.toPhc.map(_.value)) &&
    expect.same(Right("98"), BcryptVersion.`2b`.toPhc.map(_.value)) &&
    expect.same(Right("98"), BcryptVersion.`2y`.toPhc.map(_.value))
  }

  test("BcryptCost.show") {
    forEach(List(4 -> "04", 9 -> "09", 10 -> "10", 31 -> "31")) { case (cost, expected) =>
      expect.same(Right(expected), BcryptCost.fromInt(cost).map(_.show))
    }
  }

  test("BcryptCost.apply") {
    forEach(List("04" -> 4, "09" -> 9, "10" -> 10, "31" -> 31)) { case (cost, expected) =>
      expect.same(Right(expected), BcryptCost(cost).map(_.value))
    } &&
    forEach(List("4", "03", "32", "004", "+4", "-4", " 4", "\u0661\u0662")) { cost =>
      expect(BcryptCost(cost).isLeft)
    }
  }

  test("BcryptCost.fromPhc") {
    forEach(List(param"r=4" -> 4, param"r=9" -> 9, param"r=10" -> 10, param"r=31" -> 31)) {
      case (param, expected) => expect.same(Right(expected), BcryptCost.fromPhc(param).map(_.value))
    } &&
    forEach(
      List(
        param"r=04",
        param"r=012",
        param"r=+12",
        param"r=3",
        param"r=32",
        param"r=",
        param"r=1a",
        param"m=12"
      )
    )(param => expect(BcryptCost.fromPhc(param).isLeft))
  }

  test("BcryptCost.roundtrip") {
    forEach((4 to 31).toList) { value =>
      val cost = BcryptCost.fromInt(value)
      expect.same(cost, cost.flatMap(cost => BcryptCost(cost.show))) &&
      expect.same(cost, cost.flatMap(cost => BcryptCost.fromPhc(cost.toPhc)))
    }
  }

  test("Bcrypt.fromPhc.cost") {
    forEach(List("r=04", "r=012", "r=+12")) { cost =>
      expect(
        Phc
          .parse(s"$$bcrypt$$v=98$$$cost$$8/UtyCqCWPE7HAivNGxtPQ$$P8XS7GZ+/xPsNGsW877Q0/RgVBJTOBc")
          .flatMap(Bcrypt.fromPhc)
          .isLeft
      )
    }
  }

  test("BcryptHash.fromBcryptBase64") {
    expect.same(
      Right(23L),
      BcryptHash.fromBcryptBase64("TV4S6ytwfsfvkgY8jIucDrjc8deX1s.").map(_.bytes.size)
    ) &&
    expect(BcryptHash.fromBcryptBase64("TV4S6ytwfsfvkgY8jIucDrjc8deX1s ").isLeft)
  }

  test("BcryptSalt.fromBcryptBase64") {
    expect.same(
      Right(16L),
      BcryptSalt.fromBcryptBase64("DCq7YPn5Rq63x1Lad4cll.").map(_.bytes.size)
    ) &&
    expect(BcryptSalt.fromBcryptBase64("DCq7YPn5Rq63x1Lad4cl  ").isLeft)
  }

  test("BcryptSalt.instances") {
    val salt = BcryptSalt("DCq7YPn5Rq63x1Lad4cll.")
    expect.same(Right("DCq7YPn5Rq63x1Lad4cll."), salt.map(Show[BcryptSalt].show)) &&
    expect.same(salt.map(_.hashCode), salt.map(Hash[BcryptSalt].hash))
  }

  def roundtrips(bcrypt: String*): Expectations =
    forEach(bcrypt.toList) { bcrypt =>
      val parsed = Bcrypt.parse(bcrypt)
      val roundtrip = parsed.flatMap(_.toPhc).flatMap(Bcrypt.fromPhc)
      expect.same(Right(bcrypt), parsed.map(_.show)) &&
      expect.same(Right(bcrypt), roundtrip.map(_.show))
    }

  test("Bcrypt.toString") {
    expect.same(
      "Bcrypt(version = BcryptVersion(2b), cost = BcryptCost(10), salt = BcryptSalt(***), hash = BcryptHash(***))",
      bcrypt"$$2b$$10$$69SrwAoAUNC5F.gtLEvrNON6VQ5EX89vNqLEqU655Oy9PeT/HRM/a".toString
    )
  }

  test("Bcrypt.productPrefix") {
    val product: Product with Serializable =
      bcrypt"$$2b$$10$$69SrwAoAUNC5F.gtLEvrNON6VQ5EX89vNqLEqU655Oy9PeT/HRM/a"
    expect.same("Bcrypt", product.productPrefix)
  }

  test("BcryptVersion.toString") {
    expect.same("BcryptVersion(2y)", BcryptVersion.`2y`.toString)
  }

  test("BcryptVersion.productPrefix") {
    val product: Product with Serializable = BcryptVersion.`2y`
    expect.same("BcryptVersion", product.productPrefix)
  }

  test("BcryptVersion.equality") {
    expect.same(Right(BcryptVersion.`2b`), BcryptVersion("2b")) &&
    expect.same(Right(BcryptVersion.`2b`), BcryptVersion.fromPhc(version"98")) &&
    expect(BcryptVersion.`2b` != BcryptVersion.`2y`)
  }

  test("BcryptCost.toString") {
    expect.same(Right("BcryptCost(4)"), BcryptCost.fromInt(4).map(_.toString)) &&
    expect.same(Right("BcryptCost(12)"), BcryptCost.fromInt(12).map(_.toString))
  }

  test("BcryptCost.productPrefix") {
    val product: Either[PhcException, Product with Serializable] = BcryptCost.fromInt(4)
    expect.same(Right("BcryptCost"), product.map(_.productPrefix))
  }

  test("BcryptCost.equality") {
    expect.same(BcryptCost.fromInt(12), BcryptCost("12")) &&
    expect(BcryptCost.fromInt(12) != BcryptCost.fromInt(13)) &&
    expect.same(BcryptCost.fromInt(12).map(_.hashCode), BcryptCost("12").map(_.hashCode))
  }

  test("BcryptSalt.toString") {
    expect.same(
      Right("BcryptSalt(***)"),
      BcryptSalt("69SrwAoAUNC5F.gtLEvrNO").map(_.toString)
    )
  }

  test("BcryptSalt.productPrefix") {
    val product: Either[PhcException, Product with Serializable] = BcryptSalt("69SrwAoAUNC5F.gtLEvrNO")
    expect.same(Right("BcryptSalt"), product.map(_.productPrefix))
  }

  test("BcryptSalt.equality") {
    val salt = BcryptSalt("69SrwAoAUNC5F.gtLEvrNO")
    expect.same(salt, salt.flatMap(salt => BcryptSalt.fromBytes(salt.bytes))) &&
    expect(salt != BcryptSalt("FoNsj8vKI9vE1/ijbIoe6e")) &&
    expect.same(salt.map(_.hashCode), BcryptSalt("69SrwAoAUNC5F.gtLEvrNO").map(_.hashCode))
  }

  test("BcryptHash.toString") {
    expect.same(
      Right("BcryptHash(***)"),
      BcryptHash("N6VQ5EX89vNqLEqU655Oy9PeT/HRM/a").map(_.toString)
    )
  }

  test("BcryptHash.productPrefix") {
    val product: Either[PhcException, Product with Serializable] =
      BcryptHash("N6VQ5EX89vNqLEqU655Oy9PeT/HRM/a")
    expect.same(Right("BcryptHash"), product.map(_.productPrefix))
  }

  test("BcryptHash.equality") {
    val hash = BcryptHash("N6VQ5EX89vNqLEqU655Oy9PeT/HRM/a")
    expect.same(hash, hash.flatMap(hash => BcryptHash.fromBytes(hash.bytes))) &&
    expect(hash != BcryptHash("vjenGlzFMTv3maAc2wtCc8Jhf.GmRkW")) &&
    expect.same(hash.map(_.hashCode), BcryptHash("N6VQ5EX89vNqLEqU655Oy9PeT/HRM/a").map(_.hashCode))
  }

  test("BcryptVersion.unapply") {
    BcryptVersion.`2y` match {
      case BcryptVersion(value) => expect.same("2y", value)
    }
  }

  test("BcryptCost.unapply") {
    expect.same(Right(4), BcryptCost.fromInt(4).map { case BcryptCost(value) => value })
  }

  test("BcryptSalt.unapply") {
    val salt = BcryptSalt("69SrwAoAUNC5F.gtLEvrNO")
    expect.same(salt.map(_.bytes), salt.map { case BcryptSalt(bytes) => bytes })
  }

  test("BcryptHash.unapply") {
    val hash = BcryptHash("N6VQ5EX89vNqLEqU655Oy9PeT/HRM/a")
    expect.same(hash.map(_.bytes), hash.map { case BcryptHash(bytes) => bytes })
  }
}
