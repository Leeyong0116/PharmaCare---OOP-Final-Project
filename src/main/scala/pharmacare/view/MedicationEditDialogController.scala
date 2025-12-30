package pharmacare.view

import javafx.scene.control.{Alert, TextField}
import javafx.scene.control.Alert.AlertType
import javafx.fxml.FXML
import scalafx.stage.Stage
import pharmacare.model.{Medication, MedicationDAO}
import scalafx.Includes.* 

class MedicationEditDialogController:

  @FXML var nameField: TextField = _
  @FXML var typeField: TextField = _
  @FXML var priceField: TextField = _
  @FXML var descField: TextField = _
  @FXML var stockField: TextField = _

  var dialogStage: Stage = _
  var okClicked: Boolean = false
  var _medication: Option[Medication] = None

  def setMedication(med: Medication): Unit =
    _medication = Some(med)
    nameField.text = med.name.value
    typeField.text = med.medType.value
    descField.text = med.description.value
    priceField.text = med.price.value.toString
    stockField.text = med.stock.value.toString

  @FXML
 
  def handleOk(): Unit =
    if isInputValid() then

      val name  = nameField.text.value
      val medType = typeField.text.value
      val price = priceField.text.value.toDouble
      val desc  = descField.text.value
      val stock = stockField.text.value.toInt

      if _medication.isDefined then
        // Update existing medication
        val med = _medication.get
        med.name.value = name
        med.medType.value = medType
        med.description.value = desc
        med.price.value = price
        med.stock.value = stock
        MedicationDAO.save(med) 
      else
        val newMed = Medication(name, medType, desc, price, stock)
        MedicationDAO.save(newMed)

      okClicked = true
      dialogStage.close()
    else
      ()

  @FXML
  def handleCancel(): Unit =
    dialogStage.close()

  def isInputValid(): Boolean =
    var errorMessage = ""

  
    if nameField.text.value == null || nameField.text.value.isEmpty then
      errorMessage += "No valid name!\n"

    if typeField.text.value == null || typeField.text.value.isEmpty then
      errorMessage += "No valid type!\n"

    if priceField.text.value == null || priceField.text.value.isEmpty then
      errorMessage += "No valid price!\n"
    else
      try priceField.text.value.toDouble 
      catch case e: NumberFormatException => errorMessage += "Price must be a number!\n"

    if stockField.text.value == null || stockField.text.value.isEmpty then
      errorMessage += "No valid stock!\n"
    else
      try stockField.text.value.toInt   
      catch case e: NumberFormatException => errorMessage += "Stock must be an integer!\n"

    if errorMessage.isEmpty then
      true
    else
      val alert = new Alert(AlertType.ERROR)
      alert.initOwner(dialogStage)
      
      alert.title = "Invalid Fields"
      alert.headerText = "Please correct invalid fields"
      alert.contentText = errorMessage
      alert.showAndWait()
      false

end MedicationEditDialogController