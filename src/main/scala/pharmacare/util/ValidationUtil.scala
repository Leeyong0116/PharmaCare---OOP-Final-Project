package pharmacare.util

import java.util.regex.Pattern

/**
 * Utility object for handling input validation across the application.
 * Provides centralized methods for verifying data integrity, format compliance,
 * and security requirements (e.g., password strength).
 */
object ValidationUtil:

  // Regular Expression to enforce strong password policies:
  // - At least one digit
  // - At least one lowercase letter
  // - At least one uppercase letter
  // - At least one special character (@#$%^&+=!)
  // - No whitespace allowed
  // - Minimum 8 characters length
  private val PASSWORD_REGEX = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$"

  // Standard Regex for validating email formats
  private val EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"

  /**
   * Checks if a string is null or empty.
   *
   * @param input The string to check.
   * @return true if the string is null or consists only of whitespace; false otherwise.
   */
  def isEmpty(input: String): Boolean =
    input == null || input.trim.isEmpty

  /**
   * Determines if a string can be safely parsed into an Integer.
   *
   * @param input The string to parse.
   * @return true if the string represents a valid integer; false otherwise.
   */
  def isInteger(input: String): Boolean =
    try
      input.toInt
      true
    catch
      case _: NumberFormatException => false

  /**
   * Determines if a string can be safely parsed into a Double.
   *
   * @param input The string to parse.
   * @return true if the string represents a valid double; false otherwise.
   */
  def isDouble(input: String): Boolean =
    try
      input.toDouble
      true
    catch
      case _: NumberFormatException => false

  /**
   * Validates a password against the defined security policy.
   *
   * @param password The password string to validate.
   * @return true if the password meets all security criteria; false otherwise.
   */
  def isValidPassword(password: String): Boolean =
    if password == null then
      false
    else
      password.matches(PASSWORD_REGEX)

  /**
   * Validates an email address format.
   *
   * @param email The email string to validate.
   * @return true if the email format is valid; false otherwise.
   */
  def isValidEmail(email: String): Boolean =
    if email == null then
      false
    else
      email.matches(EMAIL_REGEX)

end ValidationUtil