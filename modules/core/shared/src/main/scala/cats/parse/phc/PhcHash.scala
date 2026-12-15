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
import cats.parse.phc.PhcException.InvalidHash
import scodec.bits.Bases.Alphabets.Base64NoPad
import scodec.bits.ByteVector

sealed abstract class PhcHash extends Product with Serializable {
  def bytes: ByteVector

  def toBase64NoPad: String

  def show: String
}

object PhcHash {
  def apply(hash: String): Either[PhcException, PhcHash] =
    fromBase64NoPad(hash)

  def unapply(hash: PhcHash): Some[ByteVector] =
    Some(hash.bytes)

  def fromBase64NoPad(hash: String): Either[PhcException, PhcHash] =
    if (isValidHash(hash))
      ByteVector
        .fromBase64(hash, Base64NoPad)
        .toRight(new InvalidHash("it is not valid base64 without padding"))
        .flatMap(fromBytes)
    else if (hash.isEmpty) Left(new InvalidHash("it is empty"))
    else Left(new InvalidHash("it has characters outside [A-Za-z0-9+/]"))

  def fromBytes(bytes: ByteVector): Either[PhcException, PhcHash] =
    if (bytes.nonEmpty) Right(PhcHashImpl(bytes))
    else Left(new InvalidHash("it is empty"))

  private def isValidHash(hash: String): Boolean =
    hash.nonEmpty && hash.forall(c =>
      ('A' <= c && c <= 'Z') ||
        ('a' <= c && c <= 'z') ||
        ('0' <= c && c <= '9') ||
        c == '+' || c == '/'
    )

  private final case class PhcHashImpl(override val bytes: ByteVector) extends PhcHash {
    override def toBase64NoPad: String =
      bytes.toBase64NoPad

    override def show: String =
      toBase64NoPad

    override def productPrefix: String =
      "PhcHash"

    override def toString: String =
      "PhcHash(***)"
  }

  /**
    * Parses a [[PhcHash]] with a leading `$` sign.
    */
  val parser: Parser[PhcHash] =
    Parser.char('$') *> Parser
      .charIn(('A' to 'Z') ++ ('a' to 'z') ++ ('0' to '9') :+ '+' :+ '/')
      .repAs[String]
      .mapFilter(apply(_).toOption)

  implicit val phcHashHash: Hash[PhcHash] =
    Hash.fromUniversalHashCode

  implicit val phcHashShow: Show[PhcHash] =
    Show.show(_.show)
}
