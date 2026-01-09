package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{TextField, TextArea}
import javafx.stage.Stage
import pharmacare.model.Medication
import pharmacare.dao.MedicationDAO
import pharmacare.util.{AlertUtil, ValidationUtil}
import scalafx.Includes.*

class MedicationEditDialogController:

  @FXML var nameField: TextField = _
  @FXML var brandField: TextField = _
  @FXML var formField: TextField = _
  @FXML var categoryField: TextField = _
  @FXML var symptomsField: TextField = _
  @FXML var priceField: TextField = _
  @FXML var stockField: TextField = _
  @FXML var imagePathField: TextField = _
  @FXML var descriptionArea: TextArea = _

  var dialogStage: Stage = _
  var medication: Option[Medication] = None
  var okClicked: Boolean = false

  def setMedication(med: Medication): Unit =
    this.medication = Some(med)
    nameField.text = med.name.value
    brandField.text = med.brand.value
    formField.text = med.form.value
    categoryField.text = med.category.value
    symptomsField.text = med.symptoms.value
    priceField.text = med.price.value.toString
    stockField.text = med.stock.value.toString
    imagePathField.text = med.imagePath.value
    descriptionArea.text = med.description.value
    nameField.setEditable(false)

  @FXML
  def handleOk(): Unit =
    if isInputValid() then
      val name = nameField.text.value
      val brand = brandField.text.value
      val form = formField.text.value
      val category = categoryField.text.value
      val symptoms = symptomsField.text.value
      val price = priceField.text.value.toDouble
      val stock = stockField.text.value.toInt
      val img = imagePathField.text.value
      val desc = descriptionArea.text.value

      medication match
        case Some(med) =>
          med.brand.value = brand; med.form.value = form; med.category.value = category
          med.symptoms.value = symptoms; med.price.value = price; med.stock.value = stock
          med.imagePath.value = img; med.description.value = desc
          MedicationDAO.update(med)
        case None =>
          MedicationDAO.save(new Medication(name, brand, form, category, symptoms, desc, price, stock, img))

      okClicked = true
      dialogStage.close()

  @FXML def handleCancel(): Unit = dialogStage.close()

  def isInputValid(): Boolean =
    var err = ""
    if ValidationUtil.isEmpty(nameField.text.value) then err += "Invalid Name!\n"
    if ValidationUtil.isEmpty(priceField.text.value) || !ValidationUtil.isDouble(priceField.text.value) then err += "Invalid Price!\n"
    if ValidationUtil.isEmpty(stockField.text.value) || !ValidationUtil.isInteger(stockField.text.value) then err += "Invalid Stock!\n"
    if err.isEmpty then true else { AlertUtil.showError("Invalid Fields", "Error", err); false }

end MedicationEditDialogController