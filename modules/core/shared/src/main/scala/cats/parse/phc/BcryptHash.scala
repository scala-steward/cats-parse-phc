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
import cats.parse.phc.PhcException.InvalidBcryptHash
import scodec.bits.ByteVector

sealed abstract class BcryptHash extends Product with Serializable {
  def bytes: ByteVector

  def toBcryptBase64: String

  def show: String

  def toPhc: PhcHash
}

object BcryptHash {
  def apply(hash: String): Either[PhcException, BcryptHash] =
    fromBcryptBase64(hash)

  def unapply(hash: BcryptHash): Some[ByteVector] =
    Some(hash.bytes)

  def fromBcryptBase64(hash: String): Either[PhcException, BcryptHash] =
    if (hash.length == 31)
      ByteVector
        .fromBase64(hash, BcryptBase64Alphabet)
        .toRight(new InvalidBcryptHash("it is not valid bcrypt base64"))
        .flatMap(fromBytes)
    else Left(new InvalidBcryptHash(s"expected 31 characters but got ${hash.length}"))

  def fromBytes(bytes: ByteVector): Either[PhcException, BcryptHash] =
    if (bytes.size == 23L) Right(BcryptHashImpl(bytes))
    else Left(new InvalidBcryptHash(s"expected 23 bytes but got ${bytes.size}"))

  private final case class BcryptHashImpl(override val bytes: ByteVector) extends BcryptHash {
    override def toBcryptBase64: String =
      bytes.toBase64(BcryptBase64Alphabet)

    override def show: String =
      toBcryptBase64

    override def productPrefix: String =
      "BcryptHash"

    override def toString: String =
      "BcryptHash(***)"

    override def toPhc: PhcHash =
      safe(PhcHash.fromBytes(bytes))
  }

  val parser: Parser[BcryptHash] =
    Parser
      .charIn(Seq('.', '/') ++ ('A' to 'Z') ++ ('a' to 'z') ++ ('0' to '9'))
      .repExactlyAs[String](31)
      .mapFilter(apply(_).toOption)

  implicit val bcryptHashHash: Hash[BcryptHash] =
    Hash.fromUniversalHashCode

  implicit val bcryptHashShow: Show[BcryptHash] =
    Show.show(_.show)
}
