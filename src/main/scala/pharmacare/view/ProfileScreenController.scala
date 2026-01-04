package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{ComboBox, PasswordField, TextField}
import pharmacare.model.User
import pharmacare.dao.UserDAO
import pharmacare.util.{AlertUtil, ValidationUtil} // ✅ 引入 ValidationUtil
import pharmacare.MyApp

class ProfileScreenController:

  @FXML var usernameField: TextField = _
  @FXML var roleField: TextField = _
  @FXML var passwordField: PasswordField = _
  @FXML var stateBox: ComboBox[String] = _
  @FXML var addressField: TextField = _
  @FXML var ageField: TextField = _
  @FXML var genderBox: ComboBox[String] = _

  var user: User = _

  @FXML
  def initialize(): Unit = {
    if (stateBox != null) {
      stateBox.getItems.addAll("Selangor", "Kuala Lumpur", "Penang", "Johor", "Perak", "Melaka", "Sabah", "Sarawak", "Other")
    }
    if (genderBox != null) {
      genderBox.getItems.addAll("Male", "Female", "Prefer not to say")
    }
    MyApp.currentUser.foreach(setUser)
  }

  def setUser(u: User): Unit = {
    this.user = u
    if (usernameField != null) usernameField.setText(u.username)
    if (roleField != null) roleField.setText(u.role)
    if (passwordField != null) passwordField.setText(u.password)
    if (addressField != null) addressField.setText(Option(u.address).getOrElse(""))
    if (stateBox != null) stateBox.setValue(Option(u.state).getOrElse("Selangor"))
    if (ageField != null) ageField.setText(u.age.toString)
    if (genderBox != null) genderBox.setValue(Option(u.gender).getOrElse("Prefer not to say"))
  }

  @FXML
  def handleBack(): Unit = {
    MyApp.showMainScreen()
  }

  @FXML
  def handleSave(): Unit = {
    val newPass = passwordField.getText


    if (!ValidationUtil.isValidPassword(newPass)) {
      AlertUtil.showError(
        "Weak Password",
        "Password Update Failed",
        "Password must be 8+ chars, with Upper, Lower, Digit & Symbol."
      )
      return
    }

    if (stateBox.getValue == null) {
      AlertUtil.showError("Missing Field", "Error", "Please select a State.")
      return
    }

    val updatedUser = user.copy(
      password = newPass,
      address = addressField.getText,
      state = stateBox.getValue,
      age = try { ageField.getText.toInt } catch { case _ => 0 },
      gender = genderBox.getValue
    )

    UserDAO.update(updatedUser)
    MyApp.currentUser = Some(updatedUser)
    AlertUtil.showInformation("Success", "Profile Updated", "Changes saved successfully.")
  }

end ProfileScreenController