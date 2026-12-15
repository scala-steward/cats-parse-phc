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

import com.magine.cats.parse.phc.syntax.*
import weaver.FunSuite

object PhcParamsSuite extends FunSuite {
  test("PhcParams.syntax") {
    expect.eql(List.empty[PhcParam], params"") &&
    expect.eql(List(param"a=b"), params"a=b") &&
    expect.eql(List(param"a=b", param"c=d"), params"a=b,c=d") &&
    expect.eql(List(param"a=", param"b=1"), params"a=,b=1")
  }
}
