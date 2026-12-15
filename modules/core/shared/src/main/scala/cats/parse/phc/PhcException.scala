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

import cats.parse.Parser
import scala.util.control.NoStackTrace

/**
  * Exception raised when there is an issue relating to PHC strings.
  */
abstract class PhcException(val message: String, val cause: Option[Throwable] = None)
  extends RuntimeException(message, cause.orNull)
  with NoStackTrace

object PhcException {

  /**
    * Exception raised when [[PhcParams]] have duplicate names.
    */
  final class DuplicateParamNames private[phc] (names: List[String])
    extends PhcException(s"the params have duplicate names [${names.mkString(",")}]")

  /**
    * Exception raised when a [[BcryptCost]] is not a number from 4 to 31.
    */
  final class InvalidBcryptCost private[phc] (cost: String)
    extends PhcException(s"the bcrypt cost [$cost] is invalid")

  /**
    * Exception raised when a [[BcryptHash]] is not 23 bytes
    * encoded as 31 characters of bcrypt Base64.
    */
  final class InvalidBcryptHash private[phc] (details: String)
    extends PhcException(s"the bcrypt hash is invalid: $details")

  /**
    * Exception raised when a [[BcryptSalt]] is not 16 bytes
    * encoded as 22 characters of bcrypt Base64.
    */
  final class InvalidBcryptSalt private[phc] (details: String)
    extends PhcException(s"the bcrypt salt is invalid: $details")

  /**
    * Exception raised when a [[BcryptVersion]] is not one of 2, 2a, 2b, 2x, and 2y.
    */
  final class InvalidBcryptVersion private[phc] (version: String)
    extends PhcException(s"the bcrypt version [$version] is invalid")

  /**
    * Exception raised when a [[PhcHash]] is empty or
    * not Base64 encoding without `=` padding.
    */
  final class InvalidHash private[phc] (details: String)
    extends PhcException(s"the hash is invalid: $details")

  /**
    * Exception raised when a [[PhcId]] is not 1 to 32 characters of `[a-z0-9-]`.
    */
  final class InvalidId private[phc] (id: String) extends PhcException(s"the id [$id] is invalid")

  /**
    * Exception raised when a [[PhcParam]] name is not 1 to 32
    * characters of `[a-z0-9-]`, or is the reserved name `v`.
    */
  final class InvalidParamName private[phc] (name: String)
    extends PhcException(s"the param name [$name] is invalid")

  /**
    * Exception raised when a [[PhcParam]] value has characters outside `[a-zA-Z0-9/+.-]`.
    */
  final class InvalidParamValue private[phc] (name: String, value: String)
    extends PhcException(s"the param [$name] has invalid value [$value]")

  /**
    * Exception raised when a [[PhcSalt]] is empty, has characters outside
    * `[a-zA-Z0-9/+.-]`, or cannot be decoded as Base64 without `=` padding.
    */
  final class InvalidSalt private[phc] (details: String)
    extends PhcException(s"the salt is invalid: $details")

  /**
    * Exception raised when a [[PhcVersion]] is not a decimal number without leading zeros.
    */
  final class InvalidVersion private[phc] (version: String)
    extends PhcException(s"the version [$version] is invalid")

  /**
    * Exception raised when a [[Phc]] is missing a required hash.
    */
  final class MissingHash private[phc] () extends PhcException("the hash is missing")

  /**
    * Exception raised when a [[Phc]] is missing a required param.
    */
  final class MissingParam private[phc] (name: String) extends PhcException(s"the param [$name] is missing")

  /**
    * Exception raised when a [[Phc]] is missing a required salt.
    */
  final class MissingSalt private[phc] () extends PhcException("the salt is missing")

  /**
    * Exception raised when parsing fails, with the cats-parse error as `error`.
    */
  final class ParseError private[phc] (subject: String, val error: Parser.Error)
    extends PhcException(
      s"failed to parse $subject at offset ${error.failedAtOffset}: " +
        error.expected.iterator.map(showExpectation).mkString("; ")
    )

  /**
    * Exception raised when a [[Phc]] has an id other than the expected id.
    */
  final class RejectedId private[phc] (id: String, expected: String)
    extends PhcException(s"the id [$id] was rejected, expected [$expected]")

  /**
    * Exception raised when a [[Phc]] has a version other than the expected versions.
    */
  final class RejectedVersion private[phc] (version: String, expected: List[String])
    extends PhcException(s"the version [$version] was rejected, expected [${expected.mkString(",")}]")

  /**
    * Exception raised when converting a [[BcryptVersion]] which
    * has no [[PhcVersion]], like 2 and 2x, to a [[Phc]].
    */
  final class UnsupportedBcryptVersion private[phc] (version: String)
    extends PhcException(s"the bcrypt version [$version] is not supported in PHC strings")

  private def showExpectation(expectation: Parser.Expectation): String =
    expectation match {
      case Parser.Expectation.ExpectedFailureAt(_, _) =>
        "must fail"
      case Parser.Expectation.WithContext(context, expectation) =>
        s"context: $context, ${showExpectation(expectation)}"
      case expectation =>
        Parser.Expectation.catsShowExpectation.show(expectation)
    }
}
