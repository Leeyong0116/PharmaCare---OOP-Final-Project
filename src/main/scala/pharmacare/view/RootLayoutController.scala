package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.MenuBar
import javafx.scene.input.MouseEvent
import javafx.event.ActionEvent
import pharmacare.MyApp
import pharmacare.util.AlertUtil
import scalafx.Includes.*

/**
 * Controller class for the Root Layout.
 * Manages the top-level MenuBar and global application navigation commands.
 * Implements security checks to prevent unauthorized access to menu functions.
 */
class RootLayoutController:

  // UI Component linked via FXML
  @FXML var menuBar: MenuBar = _

  /**
   * Initializes the controller class.
   * Sets up an event filter on the MenuBar to intercept mouse clicks.
   * If no user is currently logged in, the event is consumed (blocked),
   * and a warning is displayed, effectively disabling the menu for unauthenticated users.
   */
  @FXML
  def initialize(): Unit =
    if menuBar != null then
      menuBar.addEventFilter(MouseEvent.MOUSE_PRESSED, (event: MouseEvent) =>
        if MyApp.currentUser.isEmpty then
          // Stop the event propagation to prevent the menu from opening
          event.consume()

          AlertUtil.showWarning(
            "Restricted Access",
            "Login Required",
            "Please sign in to use the menu functions."
          )
      )

  // === Navigation Bar Event Handlers ===

  /**
   * Navigates the user to the Home / Main Dashboard.
   */
  @FXML
  def handleShowHome(event: ActionEvent): Unit =
    println("Navigating to Home...")
    MyApp.showMainScreen()

  /**
   * Navigates the user to the Shopping Cart screen.
   */
  @FXML
  def handleShowCart(event: ActionEvent): Unit =
    println("Navigating to Cart...")
    MyApp.showCart()

  /**
   * Terminates the application.
   */
  @FXML
  def handleClose(event: ActionEvent): Unit =
    System.exit(0)

  /**
   * Logs out the current user.
   * Clears the session data and redirects to the Login Screen.
   */
  @FXML
  def handleLogout(event: ActionEvent): Unit =
    println("User logged out.")
    MyApp.currentUser = None
    MyApp.showLoginScreen()

  /**
   * Opens the Help / About page.
   * Provides access to system documentation and support information.
   */
  @FXML
  def handleAbout(event: ActionEvent): Unit =
    println("Opening Help/About page...")
    MyApp.showHelpScreen()

end RootLayoutController