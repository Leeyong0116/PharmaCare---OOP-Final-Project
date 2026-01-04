package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, CheckBox, Label, PasswordField, TextField}
import javafx.scene.text.Text
import javafx.event.ActionEvent
import pharmacare.MyApp
import pharmacare.dao.UserDAO
import pharmacare.model.User
import pharmacare.util.AlertUtil
import java.util.prefs.Preferences
import scala.util.Random


class LoginController:

  @FXML var signInButton: Button = _
  @FXML var signUpButton: Button = _

  @FXML var usernameField: TextField = _
  @FXML var passwordField: PasswordField = _
  @FXML var errorLabel: Label = _
  @FXML var titleText: Text = _
  @FXML var submitButton: Button = _


  @FXML var rememberMeCheckBox: CheckBox = _


  var isLoginMode: Boolean = true


  val prefs: Preferences = Preferences.userNodeForPackage(classOf[LoginController])
  val PREF_USER = "username"
  val PREF_PASS = "password"
  val PREF_REMEMBER = "remember_me"

  // === 初始化 ===
  @FXML
  def initialize(): Unit = {

    if (signInButton != null && signUpButton != null) {
      signInButton.getStyleClass.remove("tab-active")
      signUpButton.getStyleClass.remove("tab-active")
      signInButton.getStyleClass.add("tab-active")

      isLoginMode = true
      if (titleText != null) titleText.setText("Welcome Back!")
      if (submitButton != null) submitButton.setText("Login")
    }


    if (rememberMeCheckBox != null) {
      val isRemembered = prefs.getBoolean(PREF_REMEMBER, false)
      if (isRemembered) {

        val savedUser = prefs.get(PREF_USER, "")
        val savedPass = prefs.get(PREF_PASS, "")

        usernameField.setText(savedUser)
        passwordField.setText(savedPass)
        rememberMeCheckBox.setSelected(true)
      }
    }
  }


  @FXML
  def switchToSignIn(event: ActionEvent): Unit =
    println("Switched to Sign In Mode")
    isLoginMode = true

    if (signInButton != null) signInButton.getStyleClass.add("tab-active")
    if (signUpButton != null) signUpButton.getStyleClass.remove("tab-active")

    if (titleText != null) titleText.setText("Welcome Back!")
    if (submitButton != null) submitButton.setText("Login")

    if (errorLabel != null) errorLabel.setVisible(false)

  @FXML
  def switchToSignUp(event: ActionEvent): Unit =
    println("Switched to Sign Up Mode")
    isLoginMode = false

    if (signUpButton != null) signUpButton.getStyleClass.add("tab-active")
    if (signInButton != null) signInButton.getStyleClass.remove("tab-active")

    if (titleText != null) titleText.setText("Create Account")
    if (submitButton != null) submitButton.setText("Register")

    if (errorLabel != null) errorLabel.setVisible(false)


  @FXML
  def handleSubmit(event: ActionEvent): Unit =
    val username = usernameField.getText.trim
    val password = passwordField.getText.trim

    if username.isEmpty || password.isEmpty then
      showError("Please enter email and password.")
      return

    if isLoginMode then
      handleLogin(username, password)
    else
      handleRegister(username, password)


  def handleLogin(user: String, pass: String): Unit =
    val userOpt = UserDAO.find(user)
    userOpt match
      case Some(u) if u.password == pass =>
        println(s"Login success: ${u.username}")


        //  save user info to local storage
        if (rememberMeCheckBox.isSelected) {

          prefs.put(PREF_USER, user)
          prefs.put(PREF_PASS, pass)
          prefs.putBoolean(PREF_REMEMBER, true)
        } else {

          prefs.remove(PREF_USER)
          prefs.remove(PREF_PASS)
          prefs.putBoolean(PREF_REMEMBER, false)
        }

        MyApp.currentUser = Some(u)
        MyApp.showMainScreen()

      case _ =>
        showError("Invalid email or password.")


  def handleRegister(user: String, pass: String): Unit =
    // 1. 验证 Email
    if !isValidEmail(user) then
      showError("Invalid Email format (e.g., test@email.com)")
      return


    if !isValidPassword(pass) then
      showError("Password must be 8+ chars, with Upper, Lower, Digit & Symbol.")
      return

    if UserDAO.find(user).isDefined then
      showError("User already exists. Please login.")
    else
      val role = if (user.toLowerCase.contains("admin")) "ADMIN" else "USER"
      val newUser = new User(user, pass, role)
      UserDAO.save(newUser)

      println(s"Register success: $user")
      MyApp.currentUser = Some(newUser)
      MyApp.showMainScreen()

  // validation logic
  def isValidEmail(email: String): Boolean =
    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    email.matches(emailRegex)

  def isValidPassword(pass: String): Boolean =
    val passwordRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$"
    pass.matches(passwordRegex)

  def showError(msg: String): Unit =
    if (errorLabel != null) {
      errorLabel.setText(msg)
      errorLabel.setVisible(true)
    }

  @FXML
  def handleForgotPassword(event: ActionEvent): Unit = {

    val emailOpt = AlertUtil.showInput("Forgot Password", "Reset Password Request", "Please enter your registered email:")

    if (emailOpt.isEmpty || emailOpt.get.trim.isEmpty) return
    val email = emailOpt.get

    if (UserDAO.find(email).isEmpty) {
      AlertUtil.showError("Error", "User Not Found", "The email provided does not exist.")
      return
    }

    val verificationCode = (100000 + Random.nextInt(900000)).toString
    println("==========================================")
    println(s" [SIMULATION] Verification Code for $email: $verificationCode")
    println("==========================================")


    val codeOpt = AlertUtil.showInput(
      "Verification",
      "Code Sent",
      "Please enter the 6-digit code shown in console:"
    )

    if (codeOpt.isEmpty || codeOpt.get != verificationCode) {
      AlertUtil.showError("Error", "Verification Failed", "Invalid verification code!")
      return
    }


    val newPassOpt = AlertUtil.showInput("New Password", "Verification Successful", "Enter your new password:")
    if (newPassOpt.isEmpty) return
    val newPass = newPassOpt.get


    if (!isValidPassword(newPass)) {
      AlertUtil.showError("Error", "Weak Password", "Password must be 8+ chars, with Upper, Lower, Digit & Symbol.")
      return
    }

    UserDAO.updatePassword(email, newPass)

    AlertUtil.showInformation("Success", "Password Reset", "Your password has been updated. Please login.")
  }
end LoginController