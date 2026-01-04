package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{ComboBox, PasswordField, TextField}
import pharmacare.model.User
import pharmacare.dao.UserDAO
import pharmacare.util.AlertUtil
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

    stateBox.getItems.addAll("Selangor", "Kuala Lumpur", "Penang", "Johor", "Perak", "Melaka", "Sabah", "Sarawak", "Other")
    genderBox.getItems.addAll("Male", "Female", "Prefer not to say")

    MyApp.currentUser.foreach(setUser)
  }

  def setUser(u: User): Unit = {
    this.user = u
    usernameField.setText(u.username)
    roleField.setText(u.role)
    passwordField.setText(u.password)
    addressField.setText(u.address)
    stateBox.setValue(u.state)
    ageField.setText(u.age.toString)
    genderBox.setValue(u.gender)
  }


  @FXML
  def handleBack(): Unit = {
    MyApp.showMainScreen()
  }

  @FXML
  def handleSave(): Unit = {

    if (isInputValid()) {
      val updatedUser = user.copy(
        password = passwordField.getText,
        address = addressField.getText,
        state = stateBox.getValue,
        age = try { ageField.getText.toInt } catch { case _ => 0 },
        gender = genderBox.getValue
      )
      UserDAO.update(updatedUser)
      MyApp.currentUser = Some(updatedUser)
      AlertUtil.showInformation("Success", "Profile Updated", "Changes saved successfully.")
    }
  }


  def isInputValid(): Boolean = true

end ProfileScreenController