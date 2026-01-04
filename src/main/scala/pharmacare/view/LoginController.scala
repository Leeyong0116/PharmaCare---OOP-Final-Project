package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, Label, PasswordField, TextField}
import javafx.scene.layout.StackPane
import javafx.scene.text.Text
import javafx.event.ActionEvent // ✅ 关键：使用 JavaFX 原生事件，防止 FXML 找不到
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
        MyApp.currentUser = Some(u)
        MyApp.showMainScreen()
      case _ =>
        showError("Invalid email or password.")

  def handleRegister(user: String, pass: String): Unit =
    if UserDAO.find(user).isDefined then
      showError("User already exists. Please login.")
    else
      val newUser = new User(user, pass, "USER")
      UserDAO.save(newUser)
      println(s"Register success: $user")
      MyApp.currentUser = Some(newUser)
      MyApp.showMainScreen()

  def showError(msg: String): Unit =
    errorLabel.setText(msg)
    errorLabel.setVisible(true)

end LoginController