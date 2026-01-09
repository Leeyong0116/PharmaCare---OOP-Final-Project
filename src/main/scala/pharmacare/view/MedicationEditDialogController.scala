package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{TextField, TextArea, Button}
import javafx.scene.image.{Image, ImageView}
import javafx.stage.{Stage, FileChooser}
import javafx.stage.FileChooser.ExtensionFilter
import pharmacare.model.Medication
import pharmacare.dao.MedicationDAO
import pharmacare.util.{AlertUtil, ValidationUtil, ImageUtil}
import scalafx.Includes.*
import java.io.File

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


  @FXML var previewImageView: ImageView = _
  @FXML var uploadButton: Button = _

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


    try {
      previewImageView.image = ImageUtil.loadProductImage(med.imagePath.value)
    } catch {
      case e: Exception => println(s"Error loading preview image: ${e.getMessage}")
    }


  @FXML
  def handleChooseImage(): Unit = {
    val fileChooser = new FileChooser()
    fileChooser.setTitle("Select Product Image")
    fileChooser.getExtensionFilters.addAll(
      new ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
    )


    val selectedFile = fileChooser.showOpenDialog(dialogStage)

    if (selectedFile != null) {
      try {

        val image = new Image(selectedFile.toURI.toString)
        previewImageView.image = image
        
        imagePathField.text = selectedFile.getName

      } catch {
        case e: Exception =>
          AlertUtil.showError("Error", "Image Load Failed", "Could not load the selected image.")
      }
    }
  }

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
      
      val img = if imagePathField.text.value.isEmpty then "default.png" else imagePathField.text.value
      val desc = descriptionArea.text.value

      medication match
        case Some(med) =>
          // Update
          med.brand.value = brand
          med.form.value = form
          med.category.value = category
          med.symptoms.value = symptoms
          med.price.value = price
          med.stock.value = stock
          med.imagePath.value = img
          med.description.value = desc
          MedicationDAO.update(med)
        case None =>
          // Create New
          val newMed = new Medication(name, brand, form, category, symptoms, desc, price, stock, img)
          MedicationDAO.save(newMed)

      okClicked = true
      dialogStage.close()

  @FXML
  def handleCancel(): Unit =
    dialogStage.close()

  def isInputValid(): Boolean =
    var errorMessage = ""
    if ValidationUtil.isEmpty(nameField.text.value) then errorMessage += "Invalid name!\n"
    if ValidationUtil.isEmpty(brandField.text.value) then errorMessage += "Invalid brand!\n"
    if ValidationUtil.isEmpty(priceField.text.value) || !ValidationUtil.isDouble(priceField.text.value) then errorMessage += "Invalid price!\n"
    if ValidationUtil.isEmpty(stockField.text.value) || !ValidationUtil.isInteger(stockField.text.value) then errorMessage += "Invalid stock!\n"

    if errorMessage.isEmpty then true
    else
      AlertUtil.showError("Invalid Fields", "Please correct invalid fields", errorMessage)
      false

end MedicationEditDialogController