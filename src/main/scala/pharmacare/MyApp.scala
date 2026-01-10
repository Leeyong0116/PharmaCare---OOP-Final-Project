package pharmacare

import javafx.fxml.FXMLLoader
import javafx.scene.layout.AnchorPane
import javafx.stage.{Modality, Stage}
import scalafx.Includes.*
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.scene.image.Image
import pharmacare.model.{Medication, User}
import pharmacare.dao.{MedicationDAO, UserDAO}
import pharmacare.util.{AlertUtil, Database}
import pharmacare.view.{LoginController, MainScreenController, MedicationEditDialogController, ProductDetailController}

import java.io.IOException

object MyApp extends JFXApp3:

  // Variable to store the currently logged-in user
  var currentUser: Option[User] = None

  // Helper method to check if the current user is an Admin
  def isAdmin: Boolean = currentUser.exists(_.isAdmin)

  // Hold a reference to the main controller if needed
  var mainController: Option[MainScreenController] = None

  // Global reference to the root layout (BorderPane)
  var rootPane: Option[scalafx.scene.layout.BorderPane] = None

  override def start(): Unit =

    // 1. Initialize Database and Tables
    Database.setupDB()

    pharmacare.util.DatabaseSeeder.seed()

    // 3. Load the Root Layout (The container for all pages)
    val rootResource = getClass.getResource("view/RootLayout.fxml")
    val loader = new FXMLLoader(rootResource)
    val rootLayout = loader.load[javafx.scene.layout.BorderPane]()

    // Wrap it in ScalaFX BorderPane and assign to global variable
    rootPane = Option(new scalafx.scene.layout.BorderPane(rootLayout))

    // 4. Set up the Primary Stage (Window)
    stage = new PrimaryStage():
      icons += new Image(getClass.getResourceAsStream("/pharmacare/Images/favicon.png"))
      title = "PharmaCare System"
      scene = new Scene(800, 600):
        root = rootPane.get

    // 5. Show the Login Screen first! (Instead of MainScreen)
    showLoginScreen()

  /**
   * Loads and displays the Login Screen.
   */
  def showLoginScreen(): Unit = {
    try {
      val resource = getClass.getResource("view/Login.fxml")
      val loader = new FXMLLoader(resource)
      val loginPage = loader.load[javafx.scene.Parent]()

      // Set the login page into the center of the root layout
      rootPane.foreach(_.center = loginPage)
    } catch {
      case e: Exception =>
        e.printStackTrace()
        println("Error loading Login.fxml")
    }
  }

  /**
   * Loads and displays the Main Dashboard (Product List).
   */
  def showMainScreen(): Unit =
    try {
      val resource = getClass.getResource("view/MainScreen.fxml")
      val loader = new FXMLLoader(resource)

      val myInterface = loader.load[javafx.scene.Parent]()
      val controller = loader.getController[MainScreenController]()
      mainController = Option(controller)

      rootPane.foreach(_.center = myInterface)
    } catch {
      case e: Exception => e.printStackTrace()
    }

  /**
   * Loads and displays the Shopping Cart.
   */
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
  

  /**
   * Opens the Medication Edit Dialog in a popup window.
   */
  def showMedicationEditDialog(medication: Option[Medication]): Boolean = {
    try
      // Load the fxml file and create a new stage for the popup dialog.
      val resource = getClass.getResource("view/MedicationEditDialog.fxml")
      val loader = new FXMLLoader(resource)
      val page = loader.load[AnchorPane]()

      // Create the dialog Stage.
      val dialogStage = new Stage()
      dialogStage.setTitle("Edit Medication")
      dialogStage.initModality(Modality.WINDOW_MODAL)
      dialogStage.initOwner(stage)
      dialogStage.setScene(new Scene(page))

      // Set the medication into the controller.
      val controller = loader.getController[MedicationEditDialogController]()
      controller.dialogStage = dialogStage

      if (medication.isDefined) then
        controller.setMedication(medication.get)

      // Show the dialog and wait until the user closes it.
      dialogStage.showAndWait()

      controller.okClicked

    catch
      case e: IOException =>
        e.printStackTrace()
        false
  }

  def showProfileScreen(): Unit = {
    try {
     
      val resource = getClass.getResource("view/ProfileScreen.fxml")
      val loader = new FXMLLoader(resource)
      val profilePage = loader.load[javafx.scene.Parent]()

      
      rootPane.foreach(_.center = profilePage)

    } catch {
      case e: Exception =>
        e.printStackTrace()
        AlertUtil.showError("Error", "Could not load profile page", e.getMessage)
    }
  }

  def showOrderHistoryScreen(): Unit = {
    try {
      val resource = getClass.getResource("view/OrderHistoryScreen.fxml")
      val loader = new FXMLLoader(resource)
      val page = loader.load[javafx.scene.Parent]()
      rootPane.foreach(_.center = page)
    } catch {
      case e: Exception => e.printStackTrace()
    }
  }

  def showProductDetail(med: Medication): Unit = {
    try {
      val resource = getClass.getResource("view/ProductDetail.fxml")
      val loader = new FXMLLoader(resource)
      val page = loader.load[javafx.scene.Parent]()

      val controller = loader.getController[ProductDetailController]()
      controller.setProduct(med)

      rootPane.foreach(_.center = page)
    } catch {
      case e: Exception => e.printStackTrace()
    }
  }

  def showSalesReport(): Unit = {
    try {
      val resource = getClass.getResource("view/SalesReport.fxml")
      val loader = new FXMLLoader(resource)
      val reportPage = loader.load[javafx.scene.Parent]()

      rootPane.foreach(_.center = reportPage)

    } catch {
      case e: Exception =>
        e.printStackTrace()
        AlertUtil.showError("Error", "Could not load Sales Report", e.getMessage)
    }
  }
end MyApp