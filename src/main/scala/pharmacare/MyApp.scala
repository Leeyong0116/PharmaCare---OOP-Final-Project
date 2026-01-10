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

/**
 * Main Application Object.
 * Acts as the entry point for the PharmaCare System and manages global state
 * (such as the current user and scene navigation).
 */
object MyApp extends JFXApp3:

  // Global variable to store the currently logged-in user session.
  // Using Option[User] allows us to handle the "not logged in" state safely.
  var currentUser: Option[User] = None

  // Helper method to determine if the active user has Administrator privileges.
  def isAdmin: Boolean = currentUser.exists(_.isAdmin)

  // Holds a reference to the main dashboard controller to allow state updates if needed.
  var mainController: Option[MainScreenController] = None

  // Global reference to the Root Layout (BorderPane).
  // This acts as the main container where different pages (Center Node) are swapped.
  var rootPane: Option[scalafx.scene.layout.BorderPane] = None

  /**
   * Application entry point.
   * Initializes the database, sets up the primary stage, and loads the initial view.
   */
  override def start(): Unit =
    // 1. Initialize Database connection and create tables if they do not exist.
    Database.setupDB()

    // 2. Seed the database with initial dummy data (Users, Medications, Orders).
    pharmacare.util.DatabaseSeeder.seed()

    // 3. Load the Root Layout (The skeleton of the UI containing the MenuBar).
    try
      val rootResource = getClass.getResource("view/RootLayout.fxml")
      if rootResource == null then throw new IOException("Cannot find RootLayout.fxml")

      val loader = new FXMLLoader(rootResource)
      val rootLayout = loader.load[javafx.scene.layout.BorderPane]()

      // Wrap the JavaFX BorderPane in a ScalaFX wrapper and assign to global variable.
      rootPane = Option(new scalafx.scene.layout.BorderPane(rootLayout))

      // 4. Configure the Primary Stage (Main Window).
      stage = new PrimaryStage():
        icons += new Image(getClass.getResourceAsStream("/pharmacare/Images/favicon.png"))
        title = "PharmaCare System"
        scene = new Scene(1000, 750): // Set default window dimensions
          root = rootPane.get

      // 5. Navigate to the Login Screen upon startup.
      showLoginScreen()

    catch
      case e: Exception =>
        e.printStackTrace()
        println("CRITICAL ERROR: Failed to start application.")

  /**
   * Navigates to the Login Screen.
   * Clears any previous session data visually by replacing the center view.
   */
  def showLoginScreen(): Unit =
    try
      val resource = getClass.getResource("view/Login.fxml")
      val loader = new FXMLLoader(resource)
      val loginPage = loader.load[javafx.scene.Parent]()

      // Set the login page into the center of the root layout.
      rootPane.foreach(_.center = loginPage)
    catch
      case e: Exception =>
        e.printStackTrace()
        println("Error loading Login.fxml")

  /**
   * Navigates to the Main Dashboard (Product Catalog).
   * This is the primary interface for browsing medications.
   */
  def showMainScreen(): Unit =
    try
      val resource = getClass.getResource("view/MainScreen.fxml")
      val loader = new FXMLLoader(resource)

      val myInterface = loader.load[javafx.scene.Parent]()
      val controller = loader.getController[MainScreenController]()

      // Store controller reference for potential cross-controller communication.
      mainController = Option(controller)

      rootPane.foreach(_.center = myInterface)
    catch
      case e: Exception => e.printStackTrace()

  /**
   * Navigates to the Shopping Cart screen.
   * Allows users to review selected items before checkout.
   */
  def showCart(): Unit =
    try
      val resource = getClass.getResource("view/Cart.fxml")
      if resource == null then
        throw new RuntimeException("Cannot find Cart.fxml! Check your file path.")

      val loader = new FXMLLoader(resource, null)
      val cartScreen = loader.load().asInstanceOf[javafx.scene.layout.Pane]
      rootPane.foreach(_.center = cartScreen)
    catch
      case e: Exception => e.printStackTrace()

  /**
   * Opens a modal dialog for editing or adding a medication.
   * This method blocks the main window until the dialog is closed.
   *
   * @param medication An Option containing the medication to edit, or None for creating a new one.
   * @return true if the user clicked OK, false otherwise.
   */
  def showMedicationEditDialog(medication: Option[Medication]): Boolean =
    try
      // Load the FXML file for the popup dialog.
      val resource = getClass.getResource("view/MedicationEditDialog.fxml")
      val loader = new FXMLLoader(resource)
      val page = loader.load[AnchorPane]()

      // Create a secondary Stage for the dialog.
      val dialogStage = new Stage()
      dialogStage.setTitle("Edit Medication")
      dialogStage.initModality(Modality.WINDOW_MODAL) // Blocks interaction with the main window
      dialogStage.initOwner(stage)
      dialogStage.setScene(new Scene(page))

      // Inject the dialog stage and data into the controller.
      val controller = loader.getController[MedicationEditDialogController]()
      controller.dialogStage = dialogStage

      if medication.isDefined then
        controller.setMedication(medication.get)

      // Show the dialog and wait until it is closed.
      dialogStage.showAndWait()

      controller.okClicked

    catch
      case e: IOException =>
        e.printStackTrace()
        false

  /**
   * Navigates to the User Profile screen.
   * Displays personal information and account details.
   */
  def showProfileScreen(): Unit =
    try
      val resource = getClass.getResource("view/ProfileScreen.fxml")
      val loader = new FXMLLoader(resource)
      val profilePage = loader.load[javafx.scene.Parent]()

      rootPane.foreach(_.center = profilePage)
    catch
      case e: Exception =>
        e.printStackTrace()
        AlertUtil.showError("Error", "Could not load profile page", e.getMessage)

  /**
   * Navigates to the Order History screen.
   * Allows users to view their past transactions.
   */
  def showOrderHistoryScreen(): Unit =
    try
      val resource = getClass.getResource("view/OrderHistoryScreen.fxml")
      val loader = new FXMLLoader(resource)
      val page = loader.load[javafx.scene.Parent]()
      rootPane.foreach(_.center = page)
    catch
      case e: Exception => e.printStackTrace()

  /**
   * Navigates to the Product Detail view.
   * Displays comprehensive information about a specific medication.
   *
   * @param med The medication object to display.
   */
  def showProductDetail(med: Medication): Unit =
    try
      val resource = getClass.getResource("view/ProductDetail.fxml")
      val loader = new FXMLLoader(resource)
      val page = loader.load[javafx.scene.Parent]()

      val controller = loader.getController[ProductDetailController]()
      controller.setProduct(med)

      rootPane.foreach(_.center = page)
    catch
      case e: Exception => e.printStackTrace()

  /**
   * Navigates to the Sales Report Dashboard.
   * Accessible only by Administrators for data analysis.
   */
  def showSalesReport(): Unit =
    try
      val resource = getClass.getResource("view/SalesReport.fxml")
      if resource == null then throw new IOException("Cannot find SalesReport.fxml")

      val loader = new FXMLLoader(resource)
      val reportPage = loader.load[javafx.scene.Parent]()

      rootPane.foreach(_.center = reportPage)
    catch
      case e: Exception =>
        e.printStackTrace()
        AlertUtil.showError("Navigation Error", "Could not load Sales Report", e.getMessage)

  /**
   * Navigates to the Help and Support screen.
   * Provides FAQs and system information.
   */
  def showHelpScreen(): Unit =
    try
      val resource = getClass.getResource("view/Help.fxml")
      if resource == null then throw new RuntimeException("Cannot find Help.fxml")

      val loader = new FXMLLoader(resource)
      val page = loader.load[javafx.scene.Parent]()

      rootPane.foreach(_.center = page)
    catch
      case e: Exception =>
        e.printStackTrace()

end MyApp