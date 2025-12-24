package sunway.view
import javafx.scene.control.{Alert, TextField}
import javafx.fxml.FXML
import scalafx.stage.Stage
import sunway.model.Medication

class MedicationEditDialogController():
  @FXML var nameField: TextField = _
  @FXML var typeField: TextField = _
  @FXML var priceField: TextField = _
  @FXML var descField: TextField = _
  @FXML var stockField: TextField = _

  var dialogStage: Stage = _
  var okClicked: Boolean = false
  
  @FXML 
  def handleOk(): Unit =
    if IsInputValid() then
      val name  = nameField.getText
      val type = typeField.getText
      val price = priceField.getText.toDouble
      val desc  = descField.getText
      val stock = stockField.getText.toInt
      
      Medication(name, type, desc, price, stock).save()
      okClicked = true
      dialogStage.close()
