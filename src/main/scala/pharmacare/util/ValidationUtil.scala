package pharmacare.util

import java.util.regex.Pattern

object ValidationUtil {


  private val PASSWORD_REGEX = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$"
  private val EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"

  def isEmpty(input: String): Boolean = {
    input == null || input.trim.isEmpty
  }

  def isInteger(input: String): Boolean = {
    try {
      input.toInt
      true
    } catch {
      case _: NumberFormatException => false
    }
  }

  def isDouble(input: String): Boolean = {
    try {
      input.toDouble
      true
    } catch {
      case _: NumberFormatException => false
    }
  }

  def isValidPassword(password: String): Boolean = {
    if (password == null) return false
    password.matches(PASSWORD_REGEX)
  }

  def isValidEmail(email: String): Boolean = {
    if (email == null) return false
    email.matches(EMAIL_REGEX)
  }
}