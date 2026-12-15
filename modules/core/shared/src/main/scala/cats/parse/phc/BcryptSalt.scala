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
import cats.parse.phc.PhcException.InvalidBcryptSalt
import scodec.bits.ByteVector

sealed abstract class BcryptSalt extends Product with Serializable {
  def bytes: ByteVector

  def toBcryptBase64: String

  def show: String

  def toPhc: PhcSalt
}

object BcryptSalt {
  def apply(salt: String): Either[PhcException, BcryptSalt] =
    fromBcryptBase64(salt)

  def unapply(salt: BcryptSalt): Some[ByteVector] =
    Some(salt.bytes)

  def fromBcryptBase64(salt: String): Either[PhcException, BcryptSalt] =
    if (salt.length == 22)
      ByteVector
        .fromBase64(salt, BcryptBase64Alphabet)
        .toRight(new InvalidBcryptSalt("it is not valid bcrypt base64"))
        .flatMap(fromBytes)
    else Left(new InvalidBcryptSalt(s"expected 22 characters but got ${salt.length}"))

  def fromBytes(bytes: ByteVector): Either[PhcException, BcryptSalt] =
    if (bytes.size == 16L) Right(BcryptSaltImpl(bytes))
    else Left(new InvalidBcryptSalt(s"expected 16 bytes but got ${bytes.size}"))

  private final case class BcryptSaltImpl(override val bytes: ByteVector) extends BcryptSalt {
    override def toBcryptBase64: String =
      bytes.toBase64(BcryptBase64Alphabet)

    override def show: String =
      toBcryptBase64

    override def productPrefix: String =
      "BcryptSalt"

    override def toString: String =
      "BcryptSalt(***)"

    override def toPhc: PhcSalt =
      safe(PhcSalt.fromBytes(bytes))
  }

  /**
    * Parses a [[BcryptSalt]] with a leading `$` sign.
    */
  val parser: Parser[BcryptSalt] =
    Parser.char('$') *> Parser
      .charIn(Seq('.', '/') ++ ('A' to 'Z') ++ ('a' to 'z') ++ ('0' to '9'))
      .repExactlyAs[String](22)
      .mapFilter(apply(_).toOption)

  implicit val bcryptSaltHash: Hash[BcryptSalt] =
    Hash.fromUniversalHashCode

  implicit val bcryptSaltShow: Show[BcryptSalt] =
    Show.show(_.show)
}
