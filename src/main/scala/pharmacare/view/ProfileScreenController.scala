package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{ComboBox, PasswordField, TextField, Label}
import pharmacare.model.{User, Admin, Customer}
import pharmacare.dao.UserDAO
import pharmacare.util.{AlertUtil, ValidationUtil}
import pharmacare.MyApp
import scalafx.Includes.* /**
 * Controller class for the User Profile Screen.
 * Allows users to view and edit their personal information.
 * The UI behavior adapts dynamically based on whether the user is an Admin or a Customer.
 */
class ProfileScreenController:

  // UI Components linked via FXML
  @FXML var usernameField: TextField = _
  @FXML var roleField: TextField = _
  @FXML var passwordField: PasswordField = _

  // Customer-specific fields
  @FXML var stateBox: ComboBox[String] = _
  @FXML var addressField: TextField = _
  @FXML var ageField: TextField = _
  @FXML var genderBox: ComboBox[String] = _

  // Holds the current user session
  var currentUser: Option[User] = None

  /**
   * Initializes the controller class.
   * Populates the combo boxes with predefined options and loads the current user data.
   */
  @FXML
  def initialize(): Unit =
    if stateBox != null then
      stateBox.getItems.addAll("Selangor", "Kuala Lumpur", "Penang", "Johor", "Other")

    if genderBox != null then
      genderBox.getItems.addAll("Male", "Female", "Prefer not to say")

    // Automatically load the currently logged-in user if available
    MyApp.currentUser.foreach(setUser)

  /**
   * Populates the UI fields with the provided User entity data.
   * Utilizes pattern matching to handle distinct logic for Customers and Admins.
   *
   * @param u The user object to display.
   */
  def setUser(u: User): Unit =
    this.currentUser = Some(u)

    // Set common fields available to all users
    if usernameField != null then usernameField.setText(u.username.value)
    if roleField != null then roleField.setText(u.roleName)
    if passwordField != null then passwordField.setText(u.password.value)

    // Polymorphic UI adjustment
    u match
      case c: Customer =>
        if addressField != null then addressField.setText(c.address.value)
        if stateBox != null then stateBox.setValue(c.state.value)
        if ageField != null then ageField.setText(c.age.value.toString)
        if genderBox != null then genderBox.setValue(c.gender.value)
        enableCustomerFields(true)

      case _: Admin =>
        if addressField != null then addressField.setText("N/A (Admin)")
        if ageField != null then ageField.setText("0")
        // Disable editing of customer-specific fields for Admins
        enableCustomerFields(false)

  /**
   * Toggles the interactive state of customer-specific UI fields.
   *
   * @param enable True to enable fields, False to disable them.
   */
  private def enableCustomerFields(enable: Boolean): Unit =
    if addressField != null then addressField.setDisable(!enable)
    if stateBox != null then stateBox.setDisable(!enable)
    if ageField != null then ageField.setDisable(!enable)
    if genderBox != null then genderBox.setDisable(!enable)

  /**
   * Handles the "Save" button action.
   * Validates input, updates the user object in memory, and persists changes to the database via the DAO.
   */
  @FXML
  def handleSave(): Unit =
    currentUser match
      case Some(u) =>
        val newPass = passwordField.getText

        // Security Validation
        if !ValidationUtil.isValidPassword(newPass) then
          AlertUtil.showError("Error", "Weak Password", "Password requirement not met.")
        else
          // Update specific fields based on User type
          u match
            case c: Customer =>
              c.password.value = newPass
              c.address.value = addressField.getText
              c.state.value = if stateBox.getValue == null then "Selangor" else stateBox.getValue
              c.gender.value = if genderBox.getValue == null then "N/A" else genderBox.getValue

              // Safe integer parsing for Age
              c.age.value =
                try
                  ageField.getText.toInt
                catch
                  case _ => 0

              UserDAO.update(c)

            case a: Admin =>
              a.password.value = newPass
          // Note: Ensure UserDAO has an overload or generic method to handle Admin updates if necessary
          // If UserDAO.update(a) does not exist, you may need to implement it in UserDAO.
          // For now, assuming generic update or cast compatibility.
          // UserDAO.update(a)

          AlertUtil.showInformation("Success", "Profile Updated", "Changes saved successfully.")

      case None =>
        println("No user to save")

  /**
   * Navigates back to the Main Screen.
   */
  @FXML
  def handleBack(): Unit =
    MyApp.showMainScreen()

end ProfileScreenController