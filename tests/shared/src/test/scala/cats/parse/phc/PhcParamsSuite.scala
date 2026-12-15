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
import weaver.FunSuite

object PhcParamsSuite extends FunSuite {
  test("PhcParams.syntax") {
    expect.eql(PhcParams.empty, params"") &&
    expect.eql(List(param"a=b"), params"a=b".toList) &&
    expect.eql(List(param"a=b", param"c=d"), params"a=b,c=d".toList) &&
    expect.eql(List(param"a=", param"b=1"), params"a=,b=1".toList)
  }

  test("PhcParams.apply") {
    expect.same(Right(PhcParams.empty), PhcParams(List.empty)) &&
    expect.same(Right(params"a=1,b=2"), PhcParams(List(param"a=1", param"b=2"))) &&
    expect.same(
      Left("the params have duplicate names [a,b]"),
      PhcParams(List(param"a=1", param"b=2", param"a=3", param"b=4")).left.map(_.message)
    ) &&
    expect.same(
      Left("the params have duplicate names [a]"),
      PhcParams(List(param"a=1", param"a=2", param"a=3")).left.map(_.message)
    )
  }

  test("PhcParams.parseSyntax.duplicateNames") {
    expect(PhcParams.parseSyntax("a=1,a=2").isLeft) &&
    expect(PhcParams.parseSyntax("a=1,b=2,a=").isLeft)
  }

  test("PhcParams.get") {
    expect.same(Some(param"b=2"), params"a=1,b=2".get("b")) &&
    expect.same(None, params"a=1,b=2".get("c"))
  }

  test("PhcParams.show") {
    expect.same("", PhcParams.empty.show) &&
    expect.same("a=1,b=", params"a=1,b=".show)
  }

  test("PhcParams.toString") {
    expect.same("PhcParams()", PhcParams.empty.toString) &&
    expect.same("PhcParams(PhcParam(a=1), PhcParam(b=))", params"a=1,b=".toString)
  }

  test("PhcParams.productPrefix") {
    val product: Product with Serializable = PhcParams.empty
    expect.same("PhcParams", product.productPrefix)
  }

  test("PhcParams.equality") {
    expect.eql(params"a=1,b=2", params"a=1,b=2") &&
    expect(params"a=1,b=2" != params"b=2,a=1") &&
    expect.same(params"a=1,b=2".hashCode, params"a=1,b=2".hashCode)
  }

  test("PhcParams.unapply") {
    params"a=1,b=" match {
      case PhcParams(params) => expect.same(List(param"a=1", param"b="), params)
    }
  }
}
