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

package com.magine.cats.parse.phc

import cats.Hash
import cats.Show
import cats.parse.Parser

sealed abstract case class PhcVersion(value: String) {
  def show: String =
    value
}

object PhcVersion {
  def apply(version: String): Either[PhcError, PhcVersion] =
    if (isValid(version))
      Right(new PhcVersion(version) {})
    else
      Left(PhcError(s"Invalid PhcVersion: $version"))

  private def isValid(version: String): Boolean =
    version.nonEmpty &&
      version.forall(c => '0' <= c && c <= '9') &&
      (version.length == 1 || version.charAt(0) != '0')

  def fromInt(version: Int): Either[PhcError, PhcVersion] =
    apply(version.toString)

  def fromLong(version: Long): Either[PhcError, PhcVersion] =
    apply(version.toString)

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
