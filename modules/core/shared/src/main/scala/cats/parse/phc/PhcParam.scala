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

import cats.Hash
import cats.Show
import cats.parse.Parser
import cats.parse.phc.PhcException.InvalidParamName
import cats.parse.phc.PhcException.InvalidParamValue
import cats.parse.phc.PhcException.ParseError

sealed abstract class PhcParam extends Product with Serializable {
  def name: String

  def value: String

  def show: String
}

object PhcParam {
  def apply(name: String, value: String): Either[PhcException, PhcParam] =
    if (isValidName(name))
      if (isValidValue(value)) Right(PhcParamImpl(name, value))
      else Left(new InvalidParamValue(name, value))
    else Left(new InvalidParamName(name))

  def unapply(param: PhcParam): Some[(String, String)] =
    Some((param.name, param.value))

  private def isValidName(name: String): Boolean =
    1 <= name.length && name.length <= 32 && name.forall(c =>
      ('a' <= c && c <= 'z') ||
        ('0' <= c && c <= '9') ||
        c == '-'
    ) && name != "v"

  private def isValidValue(value: String): Boolean =
    value.forall(c =>
      ('a' <= c && c <= 'z') ||
        ('A' <= c && c <= 'Z') ||
        ('0' <= c && c <= '9') ||
        c == '/' || c == '+' || c == '.' || c == '-'
    )

  private final case class PhcParamImpl(
    override val name: String,
    override val value: String
  ) extends PhcParam {
    override def show: String =
      s"$name=$value"

    override def productPrefix: String =
      "PhcParam"

    override def toString: String =
      s"PhcParam($name=$value)"
  }

  /**
    * Parses a [[PhcParam]] with name and value separated by `=` (equals).
    *
    * The value may be empty (e.g. `a=`).
    */
  val parser: Parser[PhcParam] = {
    val name = Parser
      .charIn(('a' to 'z') ++ ('0' to '9') :+ '-')
      .repAs[String](min = 1, max = 32)
      .filter(_ != "v")

    val value = Parser.char('=') *> Parser
      .charIn(('a' to 'z') ++ ('A' to 'Z') ++ ('0' to '9') ++ Seq('/', '+', '.', '-'))
      .repAs0[String]

    (name ~ value).mapFilter { case (name, value) => apply(name, value).toOption }
  }

  def parse(param: String): Either[PhcException, PhcParam] =
    parser.parseAll(param).left.map(new ParseError("the param", _))

  implicit val phcParamHash: Hash[PhcParam] =
    Hash.fromUniversalHashCode

  implicit val phcParamShow: Show[PhcParam] =
    Show.show(_.show)
}
