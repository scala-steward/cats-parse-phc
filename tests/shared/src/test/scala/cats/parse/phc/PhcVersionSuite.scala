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
import org.scalacheck.Gen
import weaver.SimpleIOSuite
import weaver.scalacheck.Checkers

object PhcVersionSuite extends SimpleIOSuite with Checkers {
  pureTest("PhcVersion.syntax") {
    expect.same(
      Right(version"1"),
      PhcVersion("1")
    )
  }

  pureTest("PhcVersion.apply") {
    expect(PhcVersion("0").isRight) &&
    expect(PhcVersion("10").isRight) &&
    expect(PhcVersion("").isLeft) &&
    expect(PhcVersion("00").isLeft) &&
    expect(PhcVersion("019").isLeft) &&
    expect(PhcVersion("\u0661\u0669").isLeft) &&
    expect(PhcVersion("\uFF11").isLeft)
  }

  test("PhcVersion.fromInt.neg") {
    forall(Gen.negNum[Int])(version => expect(PhcVersion.fromInt(version).isLeft))
  }

  test("PhcVersion.fromInt.nonNeg") {
    forall(Gen.chooseNum(0, Int.MaxValue)) { version =>
      expect.same(
        Right(version.toString),
        PhcVersion.fromInt(version).map(_.value)
      )
    }
  }

  test("PhcVersion.fromLong.neg") {
    forall(Gen.negNum[Long])(version => expect(PhcVersion.fromLong(version).isLeft))
  }

  test("PhcVersion.fromLong.nonNeg") {
    forall(Gen.chooseNum(0L, Long.MaxValue)) { version =>
      expect.same(
        Right(version.toString),
        PhcVersion.fromLong(version).map(_.value)
      )
    }
  }

  pureTest("PhcVersion.toString") {
    expect.same("PhcVersion(19)", version"19".toString)
  }

  pureTest("PhcVersion.productPrefix") {
    val product: Product with Serializable = version"19"
    expect.same("PhcVersion", product.productPrefix)
  }

  pureTest("PhcVersion.equality") {
    expect.eql(version"19", version"19") &&
    expect(version"19" != version"1") &&
    expect.same(version"19".hashCode, version"19".hashCode)
  }

  pureTest("PhcVersion.unapply") {
    version"19" match {
      case PhcVersion(value) => expect.same("19", value)
    }
  }
}
