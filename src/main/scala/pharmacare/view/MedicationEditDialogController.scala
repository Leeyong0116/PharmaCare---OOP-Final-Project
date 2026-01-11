package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, ComboBox, MenuButton, TextArea, TextField, CheckMenuItem}
import javafx.scene.image.{Image, ImageView}
import javafx.stage.{FileChooser, Stage}
import javafx.stage.FileChooser.ExtensionFilter
import pharmacare.model.Medication
import pharmacare.dao.MedicationDAO
import pharmacare.util.{AlertUtil, ImageUtil, ValidationUtil}
import scalafx.Includes.*
import scalafx.collections.ObservableBuffer

import scala.jdk.CollectionConverters.*
import java.io.File

/**
 * Controller for the Medication Edit/Create Dialog.
 * Handles user input for medication details.
 * Implements Dropdown Lists (ComboBoxes) for Brand, Form, and Category to ensure data integrity.
 */
class MedicationEditDialogController:


  @FXML var nameField: TextField = _
  @FXML var brandComboBox: ComboBox[String] = _
  @FXML var formComboBox: ComboBox[String] = _
  @FXML var categoryComboBox: ComboBox[String] = _
  @FXML var symptomsMenuButton: MenuButton = _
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
   * Initializes the controller class.
   * This method runs automatically after the FXML is loaded.
   * It populates the ComboBoxes with standard pharmaceutical data.
   */
  @FXML
  def initialize(): Unit =
    // 1. Define Standard Data Lists
    // Using predefined lists prevents user typos (e.g., "Pfizer" vs "pfizer")
    val brands = ObservableBuffer("PharmaCare", "Pfizer", "GSK", "Bayer", "Novartis", "Roche", "Johnson & Johnson", "Panadol")
    val forms = ObservableBuffer("Tablet", "Capsule", "Liquid", "Cream", "Injection", "Drop", "Inhaler")
    val categories = ObservableBuffer("Pain Relief", "Antibiotics", "Supplements", "First Aid", "Allergy", "Cold & Flu", "Digestive Health")
    val symptomOptions = List("Fever", "Headache", "Cough", "Flu", "Sore Throat", "Fatigue", "Nausea", "Dizziness", "Pain", "Rash")
    // 2. Bind Lists to UI Components
    brandComboBox.setItems(brands)
    formComboBox.setItems(forms)
    categoryComboBox.setItems(categories)

    symptomOptions.foreach { symptom =>
      val item = new CheckMenuItem(symptom)

      // When a user clicks a checkbox, update the button text to show what is selected
      item.setOnAction(_ => updateSymptomsDisplay())

      symptomsMenuButton.getItems.add(item)
    }

  def updateSymptomsDisplay(): Unit =
    // Filter the items to find which ones are selected
    val selectedItems = symptomsMenuButton.getItems.asScala
      .filter(item => item.asInstanceOf[CheckMenuItem].isSelected)
      .map(_.getText)

    if selectedItems.isEmpty then
      symptomsMenuButton.setText("Select Symptoms...")
    else
      // Join them with commas
      symptomsMenuButton.setText(selectedItems.mkString(", "))
  /**
   * Populates the dialog fields with data from an existing medication.
   *
   * @param med The medication object to edit.
   */
  def setMedication(med: Medication): Unit =
    this.medication = Some(med)

    nameField.text = med.name.value
    brandComboBox.setValue(med.brand.value)
    formComboBox.setValue(med.form.value)
    categoryComboBox.setValue(med.category.value)

    // --- CHANGED: Load Symptoms into Checkboxes ---
    // The database string might look like "Fever, Headache"
    val existingSymptoms = med.symptoms.value.split(",").map(_.trim).toSet

    // Loop through menu items and check the ones that exist in the database
    symptomsMenuButton.getItems.asScala.foreach { item =>
      val checkItem = item.asInstanceOf[CheckMenuItem]
      if existingSymptoms.contains(checkItem.getText) then
        checkItem.setSelected(true)
    }
    updateSymptomsDisplay() // Refresh text

    priceField.text = med.price.value.toString
    stockField.text = med.stock.value.toString
    imagePathField.text = med.imagePath.value
    descriptionArea.text = med.description.value
    nameField.setEditable(false)

    try
      previewImageView.image = ImageUtil.loadProductImage(med.imagePath.value)
    catch
      case e: Exception => println(s"Error loading preview image: ${e.getMessage}")

  /**
   * Opens a FileChooser dialog to allow the user to select a product image.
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
        val image = new Image(selectedFile.toURI.toString)
        previewImageView.image = image
        imagePathField.text = selectedFile.getName
      catch
        case e: Exception =>
          AlertUtil.showError("Error", "Image Load Failed", "Could not load the selected image.")

  /**
   * Handles the 'OK' button click.
   * Saves the data if validation passes.
   */
  @FXML
  def handleOk(): Unit =
    if isInputValid() then
      val name = nameField.text.value

      // Extract values from ComboBoxes
      // We check for null to avoid NullPointerExceptions if the box was left untouched
      val brand = if brandComboBox.getValue == null then "" else brandComboBox.getValue
      val form = if formComboBox.getValue == null then "" else formComboBox.getValue
      val category = if categoryComboBox.getValue == null then "" else categoryComboBox.getValue

      val symptoms = if symptomsMenuButton.getText == "Select Symptoms..." then "" else symptomsMenuButton.getText
      val price = priceField.text.value.toDouble
      val stock = stockField.text.value.toInt
      val img = if imagePathField.text.value.isEmpty then "default.png" else imagePathField.text.value
      val desc = descriptionArea.text.value

      medication match
        case Some(med) =>
          // Update existing medication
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
          // Create new medication
          val newMed = new Medication(name, brand, form, category, symptoms, desc, price, stock, img)
          MedicationDAO.save(newMed)

      okClicked = true
      dialogStage.close()

  @FXML
  def handleCancel(): Unit =
    dialogStage.close()

  /**
   * Validates the user input.
   * Ensures all Dropdowns have a selection and numeric fields are valid.
   */
  def isInputValid(): Boolean =
    var errorMessage = ""

    if ValidationUtil.isEmpty(nameField.text.value) then errorMessage += "Invalid name!\n"

    // Validate Dropdown Selections
    if brandComboBox.getValue == null || brandComboBox.getValue.isEmpty then
      errorMessage += "Please select a Brand!\n"

    if formComboBox.getValue == null || formComboBox.getValue.isEmpty then
      errorMessage += "Please select a Form!\n"

    if categoryComboBox.getValue == null || categoryComboBox.getValue.isEmpty then
      errorMessage += "Please select a Category!\n"

    if symptomsMenuButton.getText == "Select Symptoms..." || symptomsMenuButton.getText.isEmpty then
      errorMessage += "Please select at least one Symptom!\n"

    // Validate Numbers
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