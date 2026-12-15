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
import cats.parse.phc.PhcException.InvalidBcryptVersion
import cats.parse.phc.PhcException.RejectedVersion
import cats.parse.phc.PhcException.UnsupportedBcryptVersion

sealed abstract class BcryptVersion extends Product with Serializable {
  def value: String

  def toPhc: Either[PhcException, PhcVersion]

  def show: String
}

object BcryptVersion {
  val `2`: BcryptVersion =
    BcryptVersionImpl("2")(toPhc = unsupported("2"))

  val `2a`: BcryptVersion =
    BcryptVersionImpl("2a")(toPhc = PhcVersion("97"))

  val `2b`: BcryptVersion =
    BcryptVersionImpl("2b")(toPhc = PhcVersion("98"))

  val `2x`: BcryptVersion =
    BcryptVersionImpl("2x")(toPhc = unsupported("2x"))

  val `2y`: BcryptVersion =
    BcryptVersionImpl("2y")(toPhc = PhcVersion("98"))

  private def unsupported(version: String): Either[PhcException, PhcVersion] =
    Left(new UnsupportedBcryptVersion(version))

  private final case class BcryptVersionImpl(
    override val value: String
  )(
    override val toPhc: Either[PhcException, PhcVersion]
  ) extends BcryptVersion {
    override def show: String =
      value

    override def productPrefix: String =
      "BcryptVersion"

    override def toString: String =
      s"BcryptVersion($value)"
  }

  def apply(version: String): Either[PhcException, BcryptVersion] =
    version match {
      case "2" => Right(`2`)
      case "2a" => Right(`2a`)
      case "2b" => Right(`2b`)
      case "2x" => Right(`2x`)
      case "2y" => Right(`2y`)
      case _ => Left(new InvalidBcryptVersion(version))
    }

  def unapply(version: BcryptVersion): Some[String] =
    Some(version.value)

  /**
    * Returns bcrypt 2a for version 97 and bcrypt 2b for version 98,
    * following `@phc/bcrypt`, where 97 and 98 are the character codes
    * of `a` and `b`.
    *
    * Note bcrypt 2y (the same algorithm as 2b) also uses 98, so it is
    * returned as 2b, while bcrypt versions 2 and 2x have no version
    * for [[PhcVersion]] and fail to convert.
    */
  def fromPhc(version: PhcVersion): Either[PhcException, BcryptVersion] =
    version.value match {
      case "97" => Right(`2a`)
      case "98" => Right(`2b`)
      case _ => Left(new RejectedVersion(version.value, List("97", "98")))
    }

  /**
    * Parses a [[BcryptVersion]] with a leading `$` sign.
    */
  val parser: Parser[BcryptVersion] =
    Parser.char('$') *> Parser.oneOf(
      Parser.string("2a").as(`2a`) ::
        Parser.string("2b").as(`2b`) ::
        Parser.string("2x").as(`2x`) ::
        Parser.string("2y").as(`2y`) ::
        Parser.char('2').as(`2`) ::
        Nil
    )

  implicit val bcryptVersionHash: Hash[BcryptVersion] =
    Hash.fromUniversalHashCode

  implicit val bcryptVersionShow: Show[BcryptVersion] =
    Show.show(_.show)
}
