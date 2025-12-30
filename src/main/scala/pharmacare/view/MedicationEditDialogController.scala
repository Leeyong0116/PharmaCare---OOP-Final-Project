package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Alert, TextField, Button}
import javafx.scene.image.{Image, ImageView}
import javafx.stage.FileChooser
import java.io.File
import java.nio.file.{Files, StandardCopyOption}
import javafx.scene.control.Alert.AlertType
import scalafx.stage.Stage
import pharmacare.model.{Medication, MedicationDAO}
import scalafx.Includes.*

class MedicationEditDialogController:

  @FXML var nameField: TextField = _
  @FXML var typeField: TextField = _
  @FXML var priceField: TextField = _
  @FXML var descField: TextField = _
  @FXML var stockField: TextField = _
  @FXML var imagePreview: ImageView = _

  var dialogStage: Stage = _
  var okClicked: Boolean = false
  var _medication: Option[Medication] = None
  var currentImageFileName: String = "default.png"

  def setMedication(med: Medication): Unit =
    _medication = Some(med)
    nameField.text = med.name.value
    typeField.text = med.medType.value
    descField.text = med.description.value
    priceField.text = med.price.value.toString
    stockField.text = med.stock.value.toString

    currentImageFileName = med.imagePath.value
    loadImageToPreview(currentImageFileName)

  def loadImageToPreview(fileName: String): Unit =
    try
      // 尝试加载图片
      val imgPath = s"/pharmacare/Images/products/$fileName"
      val resource = getClass.getResource(imgPath)
      if resource != null then
        imagePreview.image = new Image(resource.toExternalForm)
      else
        // 找不到就用默认
        imagePreview.image = new Image(getClass.getResource("/pharmacare/Images/products/default.png").toExternalForm)
    catch
      case e: Exception =>
        println(s"Error loading preview: ${e.getMessage}")
        imagePreview.image = null


  @FXML
  def handleSelectImage(): Unit =
    val fileChooser = new FileChooser()
    fileChooser.setTitle("Select Product Image")

    fileChooser.getExtensionFilters.addAll(
      new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
    )


    val selectedFile = fileChooser.showOpenDialog(dialogStage)

    if (selectedFile != null) then
      try

        val targetDirectory = new File("src/main/resources/pharmacare/Images/products/")
        if (!targetDirectory.exists()) then
          targetDirectory.mkdirs() // 如果文件夹不存在就创建


        val targetFile = new File(targetDirectory, selectedFile.getName)


        Files.copy(selectedFile.toPath, targetFile.toPath, StandardCopyOption.REPLACE_EXISTING)


        currentImageFileName = selectedFile.getName
        println(s"Image copied to: ${targetFile.getAbsolutePath}")

        imagePreview.image = new Image(targetFile.toURI.toString)

      catch
        case e: Exception =>
          e.printStackTrace()
          val alert = new Alert(AlertType.ERROR)
          alert.initOwner(dialogStage)
          alert.title = "Error"
          alert.headerText = "Could not copy image"
          alert.contentText = e.getMessage
          alert.showAndWait()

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
        med.imagePath.value = currentImageFileName

        MedicationDAO.save(med)
      else
        val newMed = Medication(name, medType, desc, price, stock, currentImageFileName)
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