package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, CheckBox, Label, PasswordField, TextField}
import javafx.scene.text.Text
import javafx.event.ActionEvent
import pharmacare.MyApp
import pharmacare.dao.{UserDAO, CartItemDAO}
import pharmacare.model.{User, Admin, Customer, CartItem, Cart}
import pharmacare.util.{AlertUtil, ValidationUtil}
import java.util.prefs.Preferences
import scala.util.Random
import scalafx.beans.property.ObjectProperty

/**
 * Controller class for the Login and Registration screen.
 * Handles user authentication, account creation, and password recovery.
 */
class LoginController:

  // UI Components linked via FXML
  @FXML private var signInButton: Button = _
  @FXML private var signUpButton: Button = _
  @FXML private var usernameField: TextField = _
  @FXML private var passwordField: PasswordField = _
  @FXML private var errorLabel: Label = _
  @FXML private var titleText: Text = _
  @FXML private var submitButton: Button = _
  @FXML private var rememberMeCheckBox: CheckBox = _

  // State variable to toggle between Login and Registration modes
  var isLoginMode: Boolean = true

  // Preference storage keys for "Remember Me" functionality
  val prefs: Preferences = Preferences.userNodeForPackage(classOf[LoginController])
  val PREF_USER = "username"
  val PREF_PASS = "password"
  val PREF_REMEMBER = "remember_me"

  /**
   * Initializes the controller class.
   * Sets up the initial UI state (default to Login mode) and loads saved credentials if available.
   */
  @FXML
  def initialize(): Unit =
    if signInButton != null && signUpButton != null then
      signInButton.getStyleClass.remove("tab-active")
      signUpButton.getStyleClass.remove("tab-active")
      signInButton.getStyleClass.add("tab-active")

      isLoginMode = true
      if titleText != null then titleText.setText("Welcome Back!")
      if submitButton != null then submitButton.setText("Login")

    // Load saved credentials if "Remember Me" was checked previously
    if rememberMeCheckBox != null then
      val isRemembered = prefs.getBoolean(PREF_REMEMBER, false)
      if isRemembered then
        val savedUser = prefs.get(PREF_USER, "")
        val savedPass = prefs.get(PREF_PASS, "")

        usernameField.setText(savedUser)
        passwordField.setText(savedPass)
        rememberMeCheckBox.setSelected(true)

  /**
   * Switches the UI to "Sign In" mode.
   * Updates button styles, labels, and clears error messages.
   */
  @FXML
  def switchToSignIn(event: ActionEvent): Unit =
    isLoginMode = true
    if signInButton != null then signInButton.getStyleClass.add("tab-active")
    if signUpButton != null then signUpButton.getStyleClass.remove("tab-active")
    if titleText != null then titleText.setText("Welcome Back!")
    if submitButton != null then submitButton.setText("Login")
    if errorLabel != null then errorLabel.setVisible(false)

  /**
   * Switches the UI to "Sign Up" mode.
   * Updates button styles, labels, and clears error messages.
   */
  @FXML
  def switchToSignUp(event: ActionEvent): Unit =
    isLoginMode = false
    if signUpButton != null then signUpButton.getStyleClass.add("tab-active")
    if signInButton != null then signInButton.getStyleClass.remove("tab-active")
    if titleText != null then titleText.setText("Create Account")
    if submitButton != null then submitButton.setText("Register")
    if errorLabel != null then errorLabel.setVisible(false)

  /**
   * Handles the form submission (Login or Register).
   * Validates input fields before processing.
   */
  @FXML
  def handleSubmit(event: ActionEvent): Unit =
    val username = usernameField.getText.trim
    val password = passwordField.getText.trim

    if username.isEmpty || password.isEmpty then
      showError("Please enter email and password.")
    else
      if isLoginMode then
        handleLogin(username, password)
      else
        handleRegister(username, password)

  /**
   * Authenticates the user against the database.
   * If successful, saves credentials (if "Remember Me" is checked),
   * restores the user's persistent shopping cart, and navigates to the main screen.
   */
  def handleLogin(userStr: String, passStr: String): Unit =
    val userOpt = UserDAO.find(userStr)
    userOpt match
      case Some(u) if u.password.value == passStr =>
        println(s"Login success: ${u.username.value}")

        // Handle "Remember Me" preferences
        if rememberMeCheckBox.isSelected then
          prefs.put(PREF_USER, userStr)
          prefs.put(PREF_PASS, passStr)
          prefs.putBoolean(PREF_REMEMBER, true)
        else
          prefs.remove(PREF_USER)
          prefs.remove(PREF_PASS)
          prefs.putBoolean(PREF_REMEMBER, false)

        MyApp.currentUser = Some(u)

        // ---------------------------------------------------------
        // Cart Persistence Restoration
        // ---------------------------------------------------------
        // 1. Retrieve saved items from the database
        val savedItems = CartItemDAO.getItemsForUser(u.username.value)

        // 2. Reset the in-memory cart to prevent data duplication from previous sessions
        Cart.items.clear()

        // 3. Rehydrate the UI model with retrieved database records
        savedItems.foreach { case (med, qty) =>
          // Wrap the primitive quantity in a reactive ObjectProperty for UI binding
          Cart.items += new CartItem(med, ObjectProperty(qty))
        }
        println(s"INFO: Restored ${savedItems.length} items from database.")

        MyApp.showMainScreen()

      case _ =>
        showError("Invalid email or password.")

  /**
   * Registers a new user.
   * Validates email format and password strength. Checks for duplicate users.
   * Automatically assigns "Admin" role if the username contains "admin".
   */
  def handleRegister(userStr: String, passStr: String): Unit =
    if !ValidationUtil.isValidEmail(userStr) then
      showError("Invalid Email format (e.g., test@email.com)")
    else if !ValidationUtil.isValidPassword(passStr) then
      showError("Password must be 8+ chars, with Upper, Lower, Digit & Symbol.")
    else if UserDAO.find(userStr).isDefined then
      showError("User already exists. Please login.")
    else
      // Polymorphism: Instantiate correct User subclass based on username logic
      val newUser: User = if userStr.toLowerCase.contains("admin") then
        new Admin(userStr, passStr)
      else
        new Customer(userStr, passStr, "", "Selangor", 0, "N/A")

      UserDAO.save(newUser)
      println(s"Register success: $userStr")
      MyApp.currentUser = Some(newUser)
      MyApp.showMainScreen()

  /**
   * Handles the password recovery process.
   * Simulates email verification by printing a code to the console.
   */
  @FXML
  def handleForgotPassword(event: ActionEvent): Unit =
    val emailOpt = AlertUtil.showInput("Forgot Password", "Reset Password Request", "Please enter your registered email:")

    if emailOpt.isEmpty || emailOpt.get.trim.isEmpty then return
    val email = emailOpt.get

    if UserDAO.find(email).isEmpty then
      AlertUtil.showError("Error", "User Not Found", "The email provided does not exist.")
    else
      val verificationCode = (100000 + Random.nextInt(900000)).toString
      println(s" [SIMULATION] Verification Code for $email: $verificationCode")

      val codeOpt = AlertUtil.showInput("Verification", "Code Sent", "Please enter the 6-digit code shown in console:")
      if codeOpt.isEmpty || codeOpt.get != verificationCode then
        AlertUtil.showError("Error", "Verification Failed", "Invalid verification code!")
      else
        val newPassOpt = AlertUtil.showInput("New Password", "Verification Successful", "Enter your new password:")
        if newPassOpt.isEmpty then return
        val newPass = newPassOpt.get

        if !ValidationUtil.isValidPassword(newPass) then
          AlertUtil.showError("Error", "Weak Password", "Password must be 8+ chars, with Upper, Lower, Digit & Symbol.")
        else
          UserDAO.updatePassword(email, newPass)
          AlertUtil.showInformation("Success", "Password Reset", "Your password has been updated. Please login.")

  /**
   * Displays an error message on the UI.
   */
  def showError(msg: String): Unit =
    if errorLabel != null then
      errorLabel.setText(msg)
      errorLabel.setVisible(true)

end LoginController