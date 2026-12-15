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
import cats.parse.phc.PhcException.MissingHash
import cats.parse.phc.PhcException.MissingParam
import cats.parse.phc.PhcException.MissingSalt
import cats.parse.phc.PhcException.ParseError
import cats.parse.phc.PhcException.RejectedId

sealed abstract class Bcrypt extends Product with Serializable {
  def version: BcryptVersion

  def withVersion(version: BcryptVersion): Bcrypt

  def cost: BcryptCost

  def withCost(cost: BcryptCost): Bcrypt

  def salt: BcryptSalt

  def hash: BcryptHash

  def withHash(salt: BcryptSalt, hash: BcryptHash): Bcrypt

  def show: String

  def toPhc: Either[PhcException, Phc]
}

object Bcrypt {
  def apply(
    version: BcryptVersion,
    cost: BcryptCost,
    salt: BcryptSalt,
    hash: BcryptHash
  ): Bcrypt =
    BcryptImpl(version, cost, salt, hash)

  /**
    * Returns a [[Bcrypt]] from a [[Phc]] in the `@phc/bcrypt` format.
    *
    * A missing version is read as bcrypt 2a, like `@phc/bcrypt` does.
    */
  def fromPhc(phc: Phc): Either[PhcException, Bcrypt] =
    for {
      _ <- Either.cond(
        test = phc.id == Bcrypt.phcId,
        left = new RejectedId(phc.id.value, Bcrypt.phcId.value),
        right = ()
      )
      version <- phc.version match {
        case Some(version) => BcryptVersion.fromPhc(version)
        case None => Right(BcryptVersion.`2a`)
      }
      cost <- phc
        .param("r")
        .toRight(new MissingParam("r"))
        .flatMap(BcryptCost.fromPhc)
      salt <- phc.salt
        .toRight(new MissingSalt())
        .flatMap(_.toBytes)
        .flatMap(BcryptSalt.fromBytes)
      hash <- phc.hash
        .toRight(new MissingHash())
        .flatMap(hash => BcryptHash.fromBytes(hash.bytes))
    } yield Bcrypt(version, cost, salt, hash)

  private final case class BcryptImpl(
    override val version: BcryptVersion,
    override val cost: BcryptCost,
    override val salt: BcryptSalt,
    override val hash: BcryptHash,
  ) extends Bcrypt {
    override def withVersion(version: BcryptVersion): Bcrypt =
      copy(version = version)

    override def withCost(cost: BcryptCost): Bcrypt =
      copy(cost = cost)

    override def withHash(salt: BcryptSalt, hash: BcryptHash): Bcrypt =
      copy(salt = salt, hash = hash)

    override def show: String =
      s"$$${version.show}$$${cost.show}$$${salt.show}${hash.show}"

    override def productPrefix: String =
      "Bcrypt"

    override def toString: String =
      productElementNames
        .zip(productIterator)
        .map { case (name, value) => s"$name = $value" }
        .mkString(s"Bcrypt(", ", ", ")")

    override def toPhc: Either[PhcException, Phc] =
      version.toPhc.map { phcVersion =>
        Phc.withHash(
          id = Bcrypt.phcId,
          version = Some(phcVersion),
          params = safe(PhcParams(List(cost.toPhc))),
          salt = salt.toPhc,
          hash = hash.toPhc
        )
      }
  }

  val parser: Parser[Bcrypt] = {
    val version = BcryptVersion.parser
    val cost = BcryptCost.parser
    val salt = BcryptSalt.parser
    val hash = BcryptHash.parser

    (version ~ cost ~ salt ~ hash)
      .map { case (((version, cost), salt), hash) =>
        Bcrypt(version, cost, salt, hash)
      }
  }

  val phcId: PhcId =
    safe(PhcId("bcrypt"))

  def parse(bcrypt: String): Either[PhcException, Bcrypt] =
    parser.parseAll(bcrypt).left.map(new ParseError("the bcrypt string", _))

  implicit val bcryptHash: Hash[Bcrypt] =
    Hash.fromUniversalHashCode

  implicit val bcryptShow: Show[Bcrypt] =
    Show.show(_.show)
}
