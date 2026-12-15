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
import cats.parse.phc.PhcException.InvalidId

sealed abstract class PhcId extends Product with Serializable {
  def value: String

  def show: String
}

object PhcId {
  def apply(id: String): Either[PhcException, PhcId] =
    if (isValidId(id)) Right(PhcIdImpl(id))
    else Left(new InvalidId(id))

  def unapply(id: PhcId): Some[String] =
    Some(id.value)

  private def isValidId(id: String): Boolean =
    1 <= id.length && id.length <= 32 && id.forall(c =>
      ('a' <= c && c <= 'z') ||
        ('0' <= c && c <= '9') ||
        c == '-'
    )

  private final case class PhcIdImpl(override val value: String) extends PhcId {
    override def show: String =
      value

    override def productPrefix: String =
      "PhcId"

    override def toString: String =
      s"PhcId($value)"
  }

  /**
    * Parses a [[PhcId]] with a leading `$` sign.
    */
  val parser: Parser[PhcId] =
    Parser.char('$') *> Parser
      .charIn(('a' to 'z') ++ ('0' to '9') :+ '-')
      .repAs[String](min = 1, max = 32)
      .mapFilter(apply(_).toOption)

  implicit val phcIdHash: Hash[PhcId] =
    Hash.fromUniversalHashCode

  implicit val phcIdShow: Show[PhcId] =
    Show.show(_.value)
}
