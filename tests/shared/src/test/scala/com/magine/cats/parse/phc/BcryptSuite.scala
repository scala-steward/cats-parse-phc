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

package com.magine.cats.parse.phc

import cats.Hash
import cats.Show
import com.magine.cats.parse.phc.syntax.*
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

  test("Bcrypt.toPhc.cost") {
    expect.same(
      Right(Some("6")),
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
          "Invalid PhcId for Bcrypt: argon2id",
        phc"$$bcrypt$$v=98$$8/UtyCqCWPE7HAivNGxtPQ$$P8XS7GZ+/xPsNGsW877Q0/RgVBJTOBc" ->
          "Missing PhcParam [r] for BcryptCost",
        phc"$$bcrypt$$v=98$$r=10" ->
          "Missing PhcSalt for BcryptSalt",
        phc"$$bcrypt$$v=98$$r=10$$8/UtyCqCWPE7HAivNGxtPQ" ->
          "Missing PhcHash for BcryptHash"
      )
    ) { case (phc, message) => expect.same(Left(PhcError(message)), Bcrypt.fromPhc(phc)) }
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
}
