package sunway.view
import javafx.scene.control.{Alert, TextField}
import javafx.scene.control.Alert.AlertType
import javafx.fxml.FXML
import scalafx.stage.Stage
import sunway.model.Medication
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

  // Set medication data when editing
  def setMedication(med: Medication): Unit =
    _medication = Some(med)
    nameField.setText(med.name.value)
    typeField.setText(med.medType.value)
    descField.setText(med.description.value)
    priceField.setText(med.price.value.toString)
    stockField.setText(med.stock.value.toString)
    
    
  @FXML
  // Called when the user clicks ok.
  def handleOk(): Unit =
    if isInputValid() then
      val name  = nameField.getText()
      val medType = typeField.getText()
      val price = priceField.getText().toDouble
      val desc  = descField.getText()
      val stock = stockField.getText().toInt

      // Update existing medication if exists
      if _medication.isDefined then
        val med =_medication.get
        med.name.value = name
        med.medType.value = medType
        med.description.value = desc
        med.price.value = price
        med.stock.value = stock
        med.save()
      else
        Medication(name, medType, desc, price, stock).save()

      okClicked = true
      dialogStage.close()
    else
      ()


  def isInputValid(): Boolean =
    var errorMessage = ""

    if nameField.getText() == null || nameField.getText().isEmpty then
      errorMessage += "No valid name!\n"

    if typeField.getText() == null || typeField.getText().isEmpty then
      errorMessage += "No valid type!\n"

    if priceField.getText() == null || priceField.getText().isEmpty then
      errorMessage += "No valid price!\n"
    else
      try priceField.getText().toDouble
      catch case e: NumberFormatException => errorMessage += "Price must be a number!\n"

    if stockField.getText() == null || stockField.getText().isEmpty then
      errorMessage += "No valid stock!\n"
    else
      try stockField.getText().toInt
      catch case e: NumberFormatException => errorMessage += "Stock must be an integer!\n"

    if errorMessage.isEmpty then
      true
    else
      val alert = new Alert(AlertType.ERROR)
      alert.initOwner(dialogStage)
      alert.setTitle("Invalid Fields")
      alert.setHeaderText("Please correct invalid fields")
      alert.setContentText(errorMessage)
      alert.showAndWait()
      false
