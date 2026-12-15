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
import cats.parse.Parser0
import cats.parse.phc.PhcException.DuplicateParamNames
import cats.parse.phc.PhcException.ParseError

sealed abstract class PhcParams extends Product with Serializable {
  def toList: List[PhcParam]

  def get(name: String): Option[PhcParam]

  def show: String
}

object PhcParams {
  val empty: PhcParams =
    PhcParamsImpl(List.empty)

  def apply(params: List[PhcParam]): Either[PhcException, PhcParams] =
    if (params.isEmpty) Right(empty)
    else {
      val names = params.map(_.name)
      names.diff(names.distinct) match {
        case Nil => Right(PhcParamsImpl(params))
        case duplicates => Left(new DuplicateParamNames(duplicates.distinct))
      }
    }

  def unapply(params: PhcParams): Some[List[PhcParam]] =
    Some(params.toList)

  private final case class PhcParamsImpl(override val toList: List[PhcParam]) extends PhcParams {
    override def get(name: String): Option[PhcParam] =
      toList.find(_.name == name)

    override def show: String =
      toList.map(_.show).mkString(",")

    override def productPrefix: String =
      "PhcParams"

    override def toString: String =
      toList.mkString("PhcParams(", ", ", ")")
  }

  /**
    * Parses [[PhcParams]] with a leading `$` sign.
    *
    * Params are separated by `,` (comma). If the input cannot
    * be parsed as params, the parser instead returns empty
    * [[PhcParams]] rather than a parse failure. Params with
    * duplicate names result in a parse failure.
    */
  val parser: Parser0[PhcParams] = {
    val params = PhcParam.parser.repSep(Parser.char(',')).map(_.toList)
    (Parser.char('$') *> params).backtrack.orElse(Parser.pure(List.empty)).mapFilter(apply(_).toOption)
  }

  private val parserSyntax: Parser0[PhcParams] =
    PhcParam.parser.repSep0(Parser.char(',')).mapFilter(apply(_).toOption)

  /**
    * Parses [[PhcParams]] without leading `$` sign.
    *
    * Primarily to support `params"a=b,c=d"` String-interpolation.
    */
  def parseSyntax(params: String): Either[PhcException, PhcParams] =
    parserSyntax.parseAll(params).left.map(new ParseError("the params", _))

  implicit val phcParamsHash: Hash[PhcParams] =
    Hash.fromUniversalHashCode

  implicit val phcParamsShow: Show[PhcParams] =
    Show.show(_.show)
}
