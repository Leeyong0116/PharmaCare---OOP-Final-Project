package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{ComboBox, PasswordField, TextField, Label}
import pharmacare.model.{User, Admin, Customer}
import pharmacare.dao.UserDAO
import pharmacare.util.{AlertUtil, ValidationUtil}
import pharmacare.MyApp
import scalafx.Includes.* 

class ProfileScreenController:

  @FXML var usernameField: TextField = _
  @FXML var roleField: TextField = _
  @FXML var passwordField: PasswordField = _

 
  @FXML var stateBox: ComboBox[String] = _
  @FXML var addressField: TextField = _
  @FXML var ageField: TextField = _
  @FXML var genderBox: ComboBox[String] = _

  var currentUser: Option[User] = None

  @FXML
  def initialize(): Unit = {
   
    if (stateBox != null) stateBox.getItems.addAll("Selangor", "Kuala Lumpur", "Penang", "Johor", "Other")
    if (genderBox != null) genderBox.getItems.addAll("Male", "Female", "Prefer not to say")
    
    MyApp.currentUser.foreach(setUser)
  }

  def setUser(u: User): Unit = {
    this.currentUser = Some(u)

   
    if (usernameField != null) usernameField.setText(u.username.value)
    if (roleField != null) roleField.setText(u.roleName)
    if (passwordField != null) passwordField.setText(u.password.value)
    
    u match {
      case c: Customer =>
        if (addressField != null) addressField.setText(c.address.value)
        if (stateBox != null) stateBox.setValue(c.state.value)
        if (ageField != null) ageField.setText(c.age.value.toString)
        if (genderBox != null) genderBox.setValue(c.gender.value)
        enableCustomerFields(true)

      case _: Admin =>
        if (addressField != null) addressField.setText("N/A (Admin)")
        if (ageField != null) ageField.setText("0")
        enableCustomerFields(false) 
    }
  }

  private def enableCustomerFields(enable: Boolean): Unit = {
    if (addressField != null) addressField.setDisable(!enable)
    if (stateBox != null) stateBox.setDisable(!enable)
    if (ageField != null) ageField.setDisable(!enable)
    if (genderBox != null) genderBox.setDisable(!enable)
  }

  @FXML
  def handleSave(): Unit = {
    currentUser match {
      case Some(u) =>
        val newPass = passwordField.getText
        if (!ValidationUtil.isValidPassword(newPass)) {
          AlertUtil.showError("Error", "Weak Password", "Password requirement not met.")
          return
        }

    
        u match {
          case c: Customer =>
            c.password.value = newPass
            c.address.value = addressField.getText
            c.state.value = if (stateBox.getValue == null) "Selangor" else stateBox.getValue
            c.gender.value = if (genderBox.getValue == null) "N/A" else genderBox.getValue
            c.age.value = try { ageField.getText.toInt } catch { case _ => 0 }

            UserDAO.update(c) 

          case a: Admin =>
            a.password.value = newPass
            UserDAO.update(a)
        }

        AlertUtil.showInformation("Success", "Profile Updated", "Changes saved successfully.")

      case None =>
        println("No user to save")
    }
  }

  @FXML
  def handleBack(): Unit = MyApp.showMainScreen()

end ProfileScreenController