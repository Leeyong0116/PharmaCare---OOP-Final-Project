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

/**
 * Controller for the Medication Edit/Create Dialog.
 * Handles user input for medication details, including text fields and image selection.
 * Supports both creating new medications and editing existing ones.
 */
class MedicationEditDialogController:

  // UI Components linked via FXML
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

  // Dialog State
  var dialogStage: Stage = _
  var medication: Option[Medication] = None
  var okClicked: Boolean = false

  /**
   * Populates the dialog fields with data from an existing medication.
   * If a medication is provided (Edit Mode), the name field is set to read-only
   * as the primary key cannot be changed.
   *
   * @param med The medication object to edit.
   */
  def setMedication(med: Medication): Unit =
    this.medication = Some(med)

    // Bind data to UI fields
    nameField.text = med.name.value
    brandField.text = med.brand.value
    formField.text = med.form.value
    categoryField.text = med.category.value
    symptomsField.text = med.symptoms.value
    priceField.text = med.price.value.toString
    stockField.text = med.stock.value.toString
    imagePathField.text = med.imagePath.value
    descriptionArea.text = med.description.value

    // Disable editing of the primary key (Name) in Edit Mode
    nameField.setEditable(false)

    // Load and display the product image
    try
      previewImageView.image = ImageUtil.loadProductImage(med.imagePath.value)
    catch
      case e: Exception => println(s"Error loading preview image: ${e.getMessage}")

  /**
   * Opens a FileChooser dialog to allow the user to select a product image.
   * Filters selection to standard image formats (PNG, JPG, JPEG).
   * Updates the preview image and the image path text field upon selection.
   */
  @FXML
  def handleChooseImage(): Unit =
    val fileChooser = new FileChooser()
    fileChooser.setTitle("Select Product Image")
    fileChooser.getExtensionFilters.addAll(
      new ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
    )

    val selectedFile = fileChooser.showOpenDialog(dialogStage)

    if selectedFile != null then
      try
        // Update the image view immediately for user feedback
        val image = new Image(selectedFile.toURI.toString)
        previewImageView.image = image

        // Store the filename (Note: In a real app, file copying logic would go here)
        imagePathField.text = selectedFile.getName

      catch
        case e: Exception =>
          AlertUtil.showError("Error", "Image Load Failed", "Could not load the selected image.")

  /**
   * Handles the 'OK' button click.
   * Validates all input fields. If valid, it either creates a new medication record
   * or updates the existing one in the database using the DAO.
   */
  @FXML
  def handleOk(): Unit =
    if isInputValid() then
      // Extract data from fields
      val name = nameField.text.value
      val brand = brandField.text.value
      val form = formField.text.value
      val category = categoryField.text.value
      val symptoms = symptomsField.text.value
      val price = priceField.text.value.toDouble
      val stock = stockField.text.value.toInt

      // Default image fallback
      val img = if imagePathField.text.value.isEmpty then "default.png" else imagePathField.text.value
      val desc = descriptionArea.text.value

      medication match
        case Some(med) =>
          // UPDATE Operation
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
          // CREATE Operation
          val newMed = new Medication(name, brand, form, category, symptoms, desc, price, stock, img)
          MedicationDAO.save(newMed)

      okClicked = true
      dialogStage.close()

  /**
   * Closes the dialog without saving changes.
   */
  @FXML
  def handleCancel(): Unit =
    dialogStage.close()

  /**
   * Validates the user input.
   * Checks for empty mandatory fields and correct data types (Double for price, Int for stock).
   *
   * @return true if all inputs are valid, false otherwise.
   */
  def isInputValid(): Boolean =
    var errorMessage = ""

    if ValidationUtil.isEmpty(nameField.text.value) then errorMessage += "Invalid name!\n"
    if ValidationUtil.isEmpty(brandField.text.value) then errorMessage += "Invalid brand!\n"

    // Type validation for numeric fields
    if ValidationUtil.isEmpty(priceField.text.value) || !ValidationUtil.isDouble(priceField.text.value) then
      errorMessage += "Invalid price! Must be a number.\n"

    if ValidationUtil.isEmpty(stockField.text.value) || !ValidationUtil.isInteger(stockField.text.value) then
      errorMessage += "Invalid stock! Must be an integer.\n"

    if errorMessage.isEmpty then
      true
    else
      AlertUtil.showError("Invalid Fields", "Please correct invalid fields", errorMessage)
      false

end MedicationEditDialogController