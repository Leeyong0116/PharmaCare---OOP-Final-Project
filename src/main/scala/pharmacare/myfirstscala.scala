package pharmacare


import javafx.fxml.FXMLLoader
import javafx.scene.layout.AnchorPane
import javafx.stage.{Modality, Stage}
import scalafx.Includes.*
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.scene.image.Image
import pharmacare.model.{Medication, MedicationDAO}
import pharmacare.util.Database
import pharmacare.view.{MainScreenController, MedicationEditDialogController}
import java.net.URL
import java.io.IOException

object MyApp extends JFXApp3:

  // To know the role of user (Important! need add function to modify the value)
  var isAdmin: Boolean = true

  var mainController: Option[MainScreenController] = None


  var rootPane: Option[scalafx.scene.layout.BorderPane] = None

  override def start(): Unit =
    
    Database.setupDB()
    if (MedicationDAO.getAll().isEmpty) {
      println(" Database is empty. Seeding test data...")

      MedicationDAO.save(Medication("Panadol Actifast", "Painkiller", "Fast relief for headaches", 15.50, 50, "default.png"))
      MedicationDAO.save(Medication("Vitamin C", "Supplement", "Immune system booster", 35.00, 100, "default.png"))
      MedicationDAO.save(Medication("Cough Syrup", "Liquid", "For dry coughs", 12.00, 20, "panadol.png"))
      MedicationDAO.save(Medication("Face Mask", "Equipment", "3-ply surgical mask", 0.50, 200, "default.png"))

      println(" Test data inserted!")

      println("Debugging: Testing immediate retrieval...")
      val checkList = MedicationDAO.getAll()
      println(s"Count inside MyApp: ${checkList.length}")

      checkList.foreach { m =>
        println(s"   Found: ${m.name.value} - RM ${m.price.value}")
      }
    }
 
    val rootResource = getClass.getResource("view/RootLayout.fxml")
    val loader = new FXMLLoader(rootResource)
    val rootLayout = loader.load[javafx.scene.layout.BorderPane]() 
    
    rootPane = Option(new scalafx.scene.layout.BorderPane(rootLayout))
    
    stage = new PrimaryStage():
      icons += new Image(getClass.getResourceAsStream("/pharmacare/Images/favicon.png"))
      title = "PharmaCare System"
      scene = new Scene(800, 600):
        root = rootPane.get

  
    showMainScreen()
    
  def showMainScreen(): Unit =
    val resource = getClass.getResource("view/MainScreen.fxml")
    val loader = new FXMLLoader(resource)
    
    val myInterface = loader.load[javafx.scene.Parent]()
    val controller = loader.getController[MainScreenController]()
    mainController = Option(controller) 

    rootPane.foreach(_.center = myInterface)
  
  def showWelcome(): Unit =
    val resource = getClass.getResource("view/Welcome.fxml")
    val loader = new FXMLLoader(resource)
    val welcomeInterface = loader.load[javafx.scene.Parent]()
    rootPane.foreach(_.center = welcomeInterface)

  def showMedicationEditDialog(medication: Option[Medication]): Boolean = {
    try
      // Load the fxml file and create a new stage for the popup dialog.
      val resource = getClass.getResource("view/MedicationEditDialog.fxml")
      val loader = new FXMLLoader(resource)
      val page = loader.load[AnchorPane]()

      // Set medication data to the form.
      val dialogStage = new Stage()
      dialogStage.setTitle("Edit Medication")
      dialogStage.initModality(Modality.WINDOW_MODAL)
      dialogStage.initOwner(stage)
      dialogStage.setScene(new Scene(page))

      // Set medication into the controller
      val controller = loader.getController[MedicationEditDialogController]()
      controller.dialogStage = dialogStage

      if (medication.isDefined) then
        controller.setMedication(medication.get)

      dialogStage.showAndWait()

      controller.okClicked

    catch
      case e: IOException =>
        e.printStackTrace()
        false
  }


  def showCart(): Unit = {
    try {

      val resource = getClass.getResource("view/Cart.fxml")
      if (resource == null) {
        throw new RuntimeException("Cannot find Cart.fxml! Check your file path.")
      }

      val loader = new FXMLLoader(resource, null)


      val cartScreen = loader.load().asInstanceOf[javafx.scene.layout.Pane]

      rootPane.foreach(_.center = cartScreen)

    } catch {
      case e: Exception => e.printStackTrace()
    }
  }
end MyApp