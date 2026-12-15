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

object PhcParamSuite extends FunSuite {
  test("PhcParam.syntax") {
    expect.same(
      Right(param"a=b"),
      PhcParam("a", "b")
    )
  }

  test("PhcParam.emptyValue") {
    expect.same(
      Right(param"a="),
      PhcParam("a", "")
    )
  }

  test("PhcParam.toString") {
    expect.same("PhcParam(a=b)", param"a=b".toString) &&
    expect.same("PhcParam(a=)", param"a=".toString)
  }

  test("PhcParam.productPrefix") {
    val product: Product with Serializable = param"a=b"
    expect.same("PhcParam", product.productPrefix)
  }

  test("PhcParam.equality") {
    expect.eql(param"a=1", param"a=1") &&
    expect(param"a=1" != param"a=2") &&
    expect(param"a=1" != param"b=1") &&
    expect.same(param"a=1".hashCode, param"a=1".hashCode)
  }

  test("PhcParam.unapply") {
    param"m=65536" match {
      case PhcParam(name, value) => expect.same("m", name) && expect.same("65536", value)
    }
  }
}
