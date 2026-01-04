package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, Label, PasswordField, TextField}
import javafx.scene.text.Text
import javafx.event.ActionEvent
import pharmacare.MyApp
import pharmacare.dao.UserDAO
import pharmacare.model.User

class LoginController:


  @FXML var signInButton: Button = _
  @FXML var signUpButton: Button = _

  @FXML var usernameField: TextField = _
  @FXML var passwordField: PasswordField = _
  @FXML var errorLabel: Label = _
  @FXML var titleText: Text = _
  @FXML var submitButton: Button = _

  var isLoginMode: Boolean = true

  @FXML
  def initialize(): Unit = {
    if (signInButton != null && signUpButton != null) {
      signInButton.getStyleClass.remove("tab-active")
      signUpButton.getStyleClass.remove("tab-active")

      // 默认选中 Sign In
      signInButton.getStyleClass.add("tab-active")

      isLoginMode = true
      if (titleText != null) titleText.setText("Welcome Back!")
      if (submitButton != null) submitButton.setText("Login")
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

  // === submit ===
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

  // login
  def handleLogin(user: String, pass: String): Unit =
    val userOpt = UserDAO.find(user)
    userOpt match
      case Some(u) if u.password == pass =>
        println(s"Login success: ${u.username}")
        MyApp.currentUser = Some(u)
        MyApp.showMainScreen()
      case _ =>
        showError("Invalid email or password.")


  def handleRegister(user: String, pass: String): Unit =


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




  def isValidEmail(email: String): Boolean =

    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    email.matches(emailRegex)

  /**
   formula check password strength
   */
  def isValidPassword(pass: String): Boolean =
    val passwordRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$"
    pass.matches(passwordRegex)

  def showError(msg: String): Unit =
    if (errorLabel != null) {
      errorLabel.setText(msg)
      errorLabel.setVisible(true)
    }

end LoginController