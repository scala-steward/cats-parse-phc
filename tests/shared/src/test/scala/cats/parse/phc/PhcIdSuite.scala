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

object PhcIdSuite extends FunSuite {
  test("PhcId.syntax") {
    expect.same(
      Right(id"argon2id"),
      PhcId("argon2id")
    )
  }

  test("PhcId.toString") {
    expect.same("PhcId(argon2id)", id"argon2id".toString)
  }

  test("PhcId.productPrefix") {
    val product: Product with Serializable = id"argon2id"
    expect.same("PhcId", product.productPrefix)
  }

  test("PhcId.equality") {
    expect.eql(id"argon2id", id"argon2id") &&
    expect(id"argon2id" != id"argon2i") &&
    expect.same(id"argon2id".hashCode, id"argon2id".hashCode)
  }

  test("PhcId.unapply") {
    id"argon2id" match {
      case PhcId(value) => expect.same("argon2id", value)
    }
  }
}
