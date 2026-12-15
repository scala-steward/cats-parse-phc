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

object PhcHashSuite extends SimpleIOSuite with Checkers {
  test("PhcHash.encodeDecodeRoundtrip") {
    val gen = arbitrary[String].filter(_.nonEmpty)
    forall(gen) { s =>
      val encoded = ByteVector.encodeUtf8(s).map(_.toBase64NoPad)
      val obtained = encoded.flatMap(PhcHash(_)).flatMap(_.bytes.decodeUtf8)
      expect.same(Right(s), obtained)
    }
  }

  pureTest("PhcHash.syntax") {
    expect.same(
      Right(hash"CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno"),
      PhcHash("CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno")
    )
  }

  pureTest("PhcHash.apply") {
    expect(PhcHash("").isLeft) &&
    expect(PhcHash("A").isLeft) &&
    expect(PhcHash("AA AA").isLeft) &&
    expect(PhcHash("AA\u0000\u0000").isLeft) &&
    expect.same(Right("AA"), PhcHash("AA").map(_.show))
  }

  pureTest("PhcHash.fromBytes") {
    expect(PhcHash.fromBytes(ByteVector.empty).isLeft) &&
    expect.same(Right("AQID"), PhcHash.fromBytes(ByteVector(1, 2, 3)).map(_.show))
  }

  pureTest("PhcHash.toString") {
    expect.same("PhcHash(***)", hash"AQID".toString)
  }

  pureTest("PhcHash.productPrefix") {
    val product: Product with Serializable = hash"AQID"
    expect.same("PhcHash", product.productPrefix)
  }

  pureTest("PhcHash.equality") {
    expect.same(Right(hash"AQID"), PhcHash.fromBytes(ByteVector(1, 2, 3))) &&
    expect(hash"AQID" != hash"AQIE") &&
    expect.same(hash"AQID".hashCode, hash"AQID".hashCode)
  }

  pureTest("PhcHash.unapply") {
    hash"AQID" match {
      case PhcHash(bytes) => expect.same(ByteVector(1, 2, 3), bytes)
    }
  }
}
