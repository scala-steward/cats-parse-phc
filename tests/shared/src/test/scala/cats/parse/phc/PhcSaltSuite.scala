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

import cats.parse.phc.syntax.*
import org.scalacheck.Arbitrary.arbitrary
import scodec.bits.ByteVector
import weaver.SimpleIOSuite
import weaver.scalacheck.Checkers

object PhcSaltSuite extends SimpleIOSuite with Checkers {
  test("PhcSalt.encodeDecodeRoundtrip") {
    val gen = arbitrary[String].filter(_.nonEmpty)
    forall(gen) { salt =>
      expect.same(
        Right(salt),
        ByteVector
          .encodeUtf8(salt)
          .flatMap(PhcSalt.fromBytes)
          .flatMap(_.toBytes)
          .flatMap(_.decodeUtf8)
      )
    }
  }

  pureTest("PhcSalt.syntax") {
    expect.same(
      Right(salt"gZiV/M1gPc22ElAH/Jh1Hw"),
      PhcSalt("gZiV/M1gPc22ElAH/Jh1Hw")
    )
  }

  pureTest("PhcSalt.toString") {
    expect.same("PhcSalt(***)", salt"gZiV/M1gPc22ElAH/Jh1Hw".toString)
  }

  pureTest("PhcSalt.productPrefix") {
    val product: Product with Serializable = salt"gZiV/M1gPc22ElAH/Jh1Hw"
    expect.same("PhcSalt", product.productPrefix)
  }

  pureTest("PhcSalt.equality") {
    expect.eql(salt"gZiV/M1gPc22ElAH/Jh1Hw", salt"gZiV/M1gPc22ElAH/Jh1Hw") &&
    expect(salt"gZiV/M1gPc22ElAH/Jh1Hw" != salt"YWJjZGVmZ2g") &&
    expect.same(salt"gZiV/M1gPc22ElAH/Jh1Hw".hashCode, salt"gZiV/M1gPc22ElAH/Jh1Hw".hashCode)
  }

  pureTest("PhcSalt.unapply") {
    salt"gZiV/M1gPc22ElAH/Jh1Hw" match {
      case PhcSalt(value) => expect.same("gZiV/M1gPc22ElAH/Jh1Hw", value)
    }
  }
}
