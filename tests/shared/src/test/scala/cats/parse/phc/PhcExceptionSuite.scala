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

import cats.parse.phc.PhcException.DuplicateParamNames
import cats.parse.phc.PhcException.InvalidBcryptCost
import cats.parse.phc.PhcException.InvalidBcryptHash
import cats.parse.phc.PhcException.InvalidBcryptSalt
import cats.parse.phc.PhcException.InvalidBcryptVersion
import cats.parse.phc.PhcException.InvalidHash
import cats.parse.phc.PhcException.InvalidId
import cats.parse.phc.PhcException.InvalidParamName
import cats.parse.phc.PhcException.InvalidParamValue
import cats.parse.phc.PhcException.InvalidSalt
import cats.parse.phc.PhcException.InvalidVersion
import cats.parse.phc.PhcException.MissingHash
import cats.parse.phc.PhcException.MissingParam
import cats.parse.phc.PhcException.MissingSalt
import cats.parse.phc.PhcException.ParseError
import cats.parse.phc.PhcException.RejectedId
import cats.parse.phc.PhcException.RejectedVersion
import cats.parse.phc.PhcException.UnsupportedBcryptVersion
import cats.parse.phc.syntax.*
import scodec.bits.ByteVector
import weaver.FunSuite

object PhcExceptionSuite extends FunSuite {
  test("DuplicateParamNames") {
    forEach(
      List(
        PhcParams(List(param"a=1", param"b=2", param"a=3", param"b=4")) ->
          "the params have duplicate names [a,b]",
        PhcParams(List(param"a=1", param"a=2", param"a=3")) ->
          "the params have duplicate names [a]"
      )
    ) {
      case (Left(e: DuplicateParamNames), message) => expect.eql(message, e.message)
      case _ => failure("unexpected case")
    }
  }

  test("InvalidBcryptCost") {
    forEach(
      List(
        BcryptCost("3") -> "the bcrypt cost [3] is invalid",
        BcryptCost("4") -> "the bcrypt cost [4] is invalid",
        BcryptCost("x") -> "the bcrypt cost [x] is invalid",
        BcryptCost.fromInt(32) -> "the bcrypt cost [32] is invalid",
        BcryptCost.fromPhc(param"r=04") -> "the bcrypt cost [r=04] is invalid",
        BcryptCost.fromPhc(param"m=12") -> "the bcrypt cost [m=12] is invalid",
        Bcrypt.fromPhc(phc"$$bcrypt$$v=98$$r=+12$$8/UtyCqCWPE7HAivNGxtPQ$$P8XS7GZ+/xPsNGsW877Q0/RgVBJTOBc") ->
          "the bcrypt cost [r=+12] is invalid"
      )
    ) {
      case (Left(e: InvalidBcryptCost), message) => expect.eql(message, e.message)
      case _ => failure("unexpected case")
    }
  }

  test("InvalidBcryptHash") {
    forEach(
      List(
        BcryptHash("N6VQ5EX89vNqLEqU655Oy9PeT/HRM/") ->
          "the bcrypt hash is invalid: expected 31 characters but got 30",
        BcryptHash("N6VQ5EX89vNqLEqU655Oy9PeT/HRM/!") ->
          "the bcrypt hash is invalid: it is not valid bcrypt base64",
        BcryptHash("TV4S6ytwfsfvkgY8jIucDrjc8deX1s ") ->
          "the bcrypt hash is invalid: expected 23 bytes but got 22",
        BcryptHash.fromBytes(ByteVector.fill(22L)(0)) ->
          "the bcrypt hash is invalid: expected 23 bytes but got 22"
      )
    ) {
      case (Left(e: InvalidBcryptHash), message) => expect.eql(message, e.message)
      case _ => failure("unexpected case")
    }
  }

  test("InvalidBcryptSalt") {
    forEach(
      List(
        BcryptSalt("69SrwAoAUNC5F.gtLEvrN") ->
          "the bcrypt salt is invalid: expected 22 characters but got 21",
        BcryptSalt("69SrwAoAUNC5F.gtLEvrN!") ->
          "the bcrypt salt is invalid: it is not valid bcrypt base64",
        BcryptSalt("DCq7YPn5Rq63x1Lad4cl  ") ->
          "the bcrypt salt is invalid: expected 16 bytes but got 15",
        BcryptSalt.fromBytes(ByteVector.fill(15L)(0)) ->
          "the bcrypt salt is invalid: expected 16 bytes but got 15"
      )
    ) {
      case (Left(e: InvalidBcryptSalt), message) => expect.eql(message, e.message)
      case _ => failure("unexpected case")
    }
  }

  test("InvalidBcryptVersion") {
    BcryptVersion("2c") match {
      case Left(e: InvalidBcryptVersion) => expect.eql("the bcrypt version [2c] is invalid", e.message)
      case _ => failure("unexpected case")
    }
  }

  test("InvalidHash") {
    forEach(
      List(
        PhcHash("") -> "the hash is invalid: it is empty",
        PhcHash("AA AA") -> "the hash is invalid: it has characters outside [A-Za-z0-9+/]",
        PhcHash("A") -> "the hash is invalid: it is not valid base64 without padding",
        PhcHash.fromBytes(ByteVector.empty) -> "the hash is invalid: it is empty"
      )
    ) {
      case (Left(e: InvalidHash), message) => expect.eql(message, e.message)
      case _ => failure("unexpected case")
    }
  }

  test("InvalidId") {
    forEach(
      List(
        PhcId("Argon2") -> "the id [Argon2] is invalid",
        PhcId("") -> "the id [] is invalid"
      )
    ) {
      case (Left(e: InvalidId), message) => expect.eql(message, e.message)
      case _ => failure("unexpected case")
    }
  }

  test("InvalidParamName") {
    forEach(
      List(
        PhcParam("v", "1") -> "the param name [v] is invalid",
        PhcParam("A", "1") -> "the param name [A] is invalid"
      )
    ) {
      case (Left(e: InvalidParamName), message) => expect.eql(message, e.message)
      case _ => failure("unexpected case")
    }
  }

  test("InvalidParamValue") {
    PhcParam("a", "1 2") match {
      case Left(e: InvalidParamValue) => expect.eql("the param [a] has invalid value [1 2]", e.message)
      case _ => failure("unexpected case")
    }
  }

  test("InvalidSalt") {
    forEach(
      List(
        PhcSalt("") -> "the salt is invalid: it is empty",
        PhcSalt("a b") -> "the salt is invalid: it has characters outside [a-zA-Z0-9/+.-]",
        PhcSalt.toBase64NoPad(ByteVector.empty) -> "the salt is invalid: it is empty",
        salt"a.b".fromBase64NoPad -> "the salt is invalid: it is not valid base64 without padding"
      )
    ) {
      case (Left(e: InvalidSalt), message) => expect.eql(message, e.message)
      case _ => failure("unexpected case")
    }
  }

  test("InvalidVersion") {
    forEach(
      List(
        PhcVersion("019") -> "the version [019] is invalid",
        PhcVersion.fromInt(-1) -> "the version [-1] is invalid"
      )
    ) {
      case (Left(e: InvalidVersion), message) => expect.eql(message, e.message)
      case _ => failure("unexpected case")
    }
  }

  test("MissingHash") {
    Bcrypt.fromPhc(phc"$$bcrypt$$v=98$$r=10$$8/UtyCqCWPE7HAivNGxtPQ") match {
      case Left(e: MissingHash) => expect.eql("the hash is missing", e.message)
      case _ => failure("unexpected case")
    }
  }

  test("MissingParam") {
    Bcrypt.fromPhc(phc"$$bcrypt$$v=98$$8/UtyCqCWPE7HAivNGxtPQ$$P8XS7GZ+/xPsNGsW877Q0/RgVBJTOBc") match {
      case Left(e: MissingParam) => expect.eql("the param [r] is missing", e.message)
      case _ => failure("unexpected case")
    }
  }

  test("MissingSalt") {
    Bcrypt.fromPhc(phc"$$bcrypt$$v=98$$r=10") match {
      case Left(e: MissingSalt) => expect.eql("the salt is missing", e.message)
      case _ => failure("unexpected case")
    }
  }

  test("ParseError") {
    forEach(
      List[(Either[PhcException, Any], Int, String)](
        (
          Bcrypt.parse("$2b$6$DCq7YPn5Rq63x1Lad4cll.TV4S6ytwfsfvkgY8jIucDrjc8deX1s."),
          5,
          "failed to parse the bcrypt string at offset 5: must be a char within the range of: ['0', '9']"
        ),
        (
          Phc.parse("$Argon2id"),
          1,
          "failed to parse the PHC string at offset 1: must be char: '-'; " +
            "must be a char within the range of: ['0', '9']; " +
            "must be a char within the range of: ['a', 'z']"
        ),
        (
          PhcParam.parse("A=1"),
          0,
          "failed to parse the param at offset 0: must be char: '-'; " +
            "must be a char within the range of: ['0', '9']; " +
            "must be a char within the range of: ['a', 'z']"
        )
      )
    ) {
      case (Left(e: ParseError), offset, message) =>
        expect.eql(offset, e.error.failedAtOffset) &&
        expect.eql(message, e.message)
      case _ => failure("unexpected case")
    }
  }

  test("ParseError.params") {
    PhcParams.parseSyntax("a=1,a=2") match {
      case Left(e: ParseError) => expect(e.message.startsWith("failed to parse the params at offset "))
      case _ => failure("unexpected case")
    }
  }

  test("RejectedId") {
    Bcrypt.fromPhc(
      phc"$$argon2id$$v=98$$r=10$$8/UtyCqCWPE7HAivNGxtPQ$$P8XS7GZ+/xPsNGsW877Q0/RgVBJTOBc"
    ) match {
      case Left(e: RejectedId) => expect.eql("the id [argon2id] was rejected, expected [bcrypt]", e.message)
      case _ => failure("unexpected case")
    }
  }

  test("RejectedVersion") {
    forEach(
      List(
        BcryptVersion.fromPhc(version"19"),
        Bcrypt.fromPhc(phc"$$bcrypt$$v=19$$r=10$$8/UtyCqCWPE7HAivNGxtPQ$$P8XS7GZ+/xPsNGsW877Q0/RgVBJTOBc")
      )
    ) {
      case Left(e: RejectedVersion) =>
        expect.eql("the version [19] was rejected, expected [97,98]", e.message)
      case _ => failure("unexpected case")
    }
  }

  test("UnsupportedBcryptVersion") {
    forEach(List(BcryptVersion.`2`, BcryptVersion.`2x`)) { version =>
      version.toPhc match {
        case Left(e: UnsupportedBcryptVersion) =>
          expect.eql(s"the bcrypt version [${version.show}] is not supported in PHC strings", e.message)
        case _ => failure("unexpected case")
      }
    }
  }

  test("PhcException.message.excludesSaltAndHash") {
    val phcSalt = "gZiV/M1gPc22ElAH/Jh1Hw"
    val phcHash = "CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno"
    val bcryptSalt = "69SrwAoAUNC5F.gtLEvrNO"
    val bcryptHash = "N6VQ5EX89vNqLEqU655Oy9PeT/HRM/a"
    val phc = s"$$argon2id$$v=19$$m=65536,t=2,p=1$$$phcSalt$$$phcHash"
    val bcrypt = s"$$2b$$10$$$bcryptSalt$bcryptHash"

    forEach(
      List[Either[PhcException, Any]](
        Phc.parse(phc + "$"),
        Phc.parse(phc + "!"),
        Bcrypt.parse(bcrypt + "!"),
        Bcrypt.parse(bcrypt.replace("$10$", "$1$")),
        Bcrypt.parse(bcrypt.replace("$2b$", "$2x$")).flatMap(_.toPhc),
        PhcSalt(phcSalt + " "),
        PhcSalt(phcSalt + ".").flatMap(_.fromBase64NoPad),
        PhcHash(phcHash + " "),
        BcryptSalt(bcryptSalt + "A"),
        BcryptHash(bcryptHash + "A"),
        Phc.parse(s"$$argon2id$$v=98$$r=10$$$phcSalt$$$phcHash").flatMap(Bcrypt.fromPhc),
        Phc.parse(s"$$bcrypt$$v=98$$r=10$$$phcHash$$$phcHash").flatMap(Bcrypt.fromPhc),
        Phc.parse(s"$$bcrypt$$v=98$$r=10$$$phcSalt$$$phcSalt").flatMap(Bcrypt.fromPhc)
      )
    ) {
      case Left(e) =>
        forEach(List(phcSalt, phcHash, bcryptSalt, bcryptHash))(secret => expect(!e.message.contains(secret)))
      case Right(_) => failure("unexpected case")
    }
  }
}
