package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{ComboBox, PasswordField, TextField}
import javafx.stage.Stage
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

  var dialogStage: Stage = _
  var user: User = _
  var okClicked: Boolean = false

  @FXML
  def initialize(): Unit = {

    stateBox.getItems.addAll(
      "Selangor", "Kuala Lumpur", "Penang", "Johor", "Perak",
      "Melaka", "Negeri Sembilan", "Kedah", "Pahang",
      "Terengganu", "Kelantan", "Perlis", "Sabah", "Sarawak", "Labuan", "Putrajaya"
    )

    genderBox.getItems.addAll("Male", "Female", "Prefer not to say")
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
  def handleSave(): Unit = {
    if (isInputValid()) {

      val updatedUser = user.copy(
        password = passwordField.getText,
        address = addressField.getText,
        state = stateBox.getValue,
        age = ageField.getText.toInt,
        gender = genderBox.getValue
      )


      UserDAO.update(updatedUser)

      MyApp.currentUser = Some(updatedUser)

      AlertUtil.showInformation("Success", "Profile Updated", "Your details have been saved successfully.")

      okClicked = true
      dialogStage.close()
    }
  }

  @FXML
  def handleCancel(): Unit = {
    dialogStage.close()
  }

  def isInputValid(): Boolean = {
    var errorMessage = ""

    if (passwordField.getText == null || passwordField.getText.length == 0)
      errorMessage += "Invalid password!\n"

    if (stateBox.getValue == null)
      errorMessage += "Please select a state!\n"

    try {
      val age = ageField.getText.toInt
      if (age < 0 || age > 120) errorMessage += "Invalid age!\n"
    } catch {
      case e: NumberFormatException => errorMessage += "Age must be a number!\n"
    }

    if (errorMessage.length == 0) true
    else {
      AlertUtil.showError("Invalid Fields", "Please correct invalid fields", errorMessage)
      false
    }
  }

end ProfileScreenController