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
import cats.parse.phc.PhcException.InvalidVersion

sealed abstract class PhcVersion extends Product with Serializable {
  def value: String

  def show: String
}

object PhcVersion {
  def apply(version: String): Either[PhcException, PhcVersion] =
    if (isValid(version))
      Right(PhcVersionImpl(version))
    else
      Left(new InvalidVersion(version))

  def unapply(version: PhcVersion): Some[String] =
    Some(version.value)

  private def isValid(version: String): Boolean =
    version.nonEmpty &&
      version.forall(c => '0' <= c && c <= '9') &&
      (version.length == 1 || version.charAt(0) != '0')

  def fromInt(version: Int): Either[PhcException, PhcVersion] =
    apply(version.toString)

  def fromLong(version: Long): Either[PhcException, PhcVersion] =
    apply(version.toString)

  private final case class PhcVersionImpl(override val value: String) extends PhcVersion {
    override def show: String =
      value

    override def productPrefix: String =
      "PhcVersion"

    override def toString: String =
      s"PhcVersion($value)"
  }

  /**
    * Parses a [[PhcVersion]] with leading `\$v=` identification.
    *
    * The version must not have leading zeros (e.g. `19`, not `019`).
    */
  val parser: Parser[PhcVersion] =
    Parser.string("$v=") *> Parser
      .charIn('0' to '9')
      .repAs[String](min = 1)
      .mapFilter(apply(_).toOption)

  implicit val phcVersionHash: Hash[PhcVersion] =
    Hash.fromUniversalHashCode

  implicit val phcVersionShow: Show[PhcVersion] =
    Show.show(_.value)
}
