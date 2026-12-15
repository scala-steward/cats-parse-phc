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
import weaver.Expectations
import weaver.FunSuite

object PhcSuite extends FunSuite {
  test("Phc.parseShowRoundtrip") {
    roundtrips(
      "$argon2id$v=19$m=65536,t=2,p=1$gZiV/M1gPc22ElAH/Jh1Hw$CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno",
      "$argon2id$v=1$gZiV/M1gPc22ElAH/Jh1Hw$CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno",
      "$argon2id$gZiV/M1gPc22ElAH/Jh1Hw$CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno",
      "$argon2id$gZiV/M1gPc22ElAH/Jh1Hw",
      "$argon2id$m=65536,t=2,p=1$gZiV/M1gPc22ElAH/Jh1Hw",
      "$argon2id$m=65536,t=2,p=1",
      "$argon2id",
      "$argon2id$v=19$t=3,m=4096,p=1$kWrEYCehhSi/oACgEp+x0g$1ktYoey8htWFAogDJPqocb+BjWzMCNQmEcVHpgPvkDU",
      "$argon2i$v=19$m=20,t=5,p=2$YWJjZGVmZ2g$ofbPZ/PKZ+20npB3CfQo16DcoVfBAGeHgQ",
      "$argon2d$v=19$m=20,t=5,p=2$YWJjZGVmZ2g$+4w43jvuj098fzDQhf66chupETuLCTOIqQ",
      "$argon2id$v=19$m=32,t=3,p=4$YWJjZGVmZ2g$BHGzonyRk5fqnDzYc27Y4RaCJPQFjbGxvuXFLyQW",
      "$bcrypt$v=98$r=10$ZOz3nZnj9eKD7Npwm40d1w$XKFAAt31RXowEKMIHbyaECKcuzZlfj4",
      "$x$a=,b=1$c2FsdA",
      "$x$a=1,b=$c2FsdA",
      "$x$a=",
      "$x$v=0$a=1",
    )
  }

  test("Phc.parse.versionLeadingZero") {
    expect(Phc.parse("$x$v=019").isLeft) &&
    expect(Phc.parse("$x$v=00$a=1").isLeft)
  }

  test("Phc.parse.duplicateParams") {
    expect(Phc.parse("$x$a=1,a=2").isLeft) &&
    expect(Phc.parse("$x$a=1,b=2,a=$c2FsdA").isLeft)
  }

  test("Phc.parse.invalid") {
    forEach(
      List(
        "",
        "argon2id",
        "$Argon2id",
        "$" + "a" * 33,
        "$x$v=",
        "$x$v=-1",
        "$x$v=1a",
        "$x$v=1$v=2",
        "$x$a=1$v=1",
        "$x$A=1",
        "$x$" + "a" * 33 + "=1",
        "$x$a=1,",
        "$x$a=b=c",
        "$x$a=1 2",
        "$x$$aGFzaA",
        "$x$c2Fs dA",
        "$x$c2FsdA$",
        "$x$c2FsdA$aGFzaA==",
        "$x$c2FsdA$aGFza",
        "$x$c2FsdA$aGFz.aA",
        "$x$c2FsdA$aGFzaA$x"
      )
    )(phc => expect(Phc.parse(phc).isLeft))
  }

  test("Phc.parse.trailingBits") {
    expect.same(Right("$x$c2FsdA$aGFzaA"), Phc.parse("$x$c2FsdA$aGFzaB").map(_.show))
  }

  test("Phc.withParams") {
    val original = phc"$$x$$a=1$$c2FsdA"
    expect.same("$x$a=2,b=3$c2FsdA", original.withParams(params"a=2,b=3").show) &&
    expect.same("$x$c2FsdA", original.withoutParams.show) &&
    expect.same(Some(param"b=3"), original.withParams(params"a=2,b=3").param("b"))
  }

  test("Phc.syntax") {
    expect.same(
      Right(
        phc"$$argon2id$$v=19$$m=65536,t=2,p=1$$gZiV/M1gPc22ElAH/Jh1Hw$$CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno"
      ),
      Phc.parse(
        "$argon2id$v=19$m=65536,t=2,p=1$gZiV/M1gPc22ElAH/Jh1Hw$CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno"
      )
    )
  }

  def roundtrips(phc: String*): Expectations =
    forEach(phc.toList)(phc => expect.same(Right(phc), Phc.parse(phc).map(_.show)))

  test("Phc.toString") {
    expect.same(
      "Phc(id = PhcId(argon2id), version = Some(PhcVersion(19)), params = PhcParams(PhcParam(m=65536), PhcParam(t=2), PhcParam(p=1)), salt = Some(PhcSalt(***)), hash = Some(PhcHash(***)))",
      phc"$$argon2id$$v=19$$m=65536,t=2,p=1$$gZiV/M1gPc22ElAH/Jh1Hw$$CWOrkoo7oJBQ/iyh7uJ0LO2aLEfrHwTWllSAxT0zRno".toString
    )
  }

  test("Phc.productPrefix") {
    val product: Product with Serializable = phc"$$argon2id"
    expect.same("Phc", product.productPrefix)
  }
}
