package pharmacare.view

import javafx.fxml.FXML
// Added Menu, MenuItem, SeparatorMenuItem to imports
import javafx.scene.control.{MenuBar, Menu, MenuItem, SeparatorMenuItem}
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

  // UI Components linked via FXML
  @FXML var menuBar: MenuBar = _

  // Linked items for dynamic visibility
  @FXML var viewMenu: Menu = _
  @FXML var adminSeparator: SeparatorMenuItem = _
  @FXML var salesReportItem: MenuItem = _

  /**
   * Initializes the controller class.
   * Sets up event filters and dynamic visibility logic.
   */
  @FXML
  def initialize(): Unit =

    if menuBar != null then
      menuBar.addEventFilter(MouseEvent.MOUSE_PRESSED, (event: MouseEvent) =>
        if MyApp.currentUser.isEmpty then
          event.consume()
          AlertUtil.showWarning(
            "Restricted Access",
            "Login Required",
            "Please sign in to use the menu functions."
          )
      )


    if viewMenu != null then
      viewMenu.setOnShowing(_ =>
        val isAdmin = MyApp.isAdmin

        if adminSeparator != null then adminSeparator.setVisible(isAdmin)
        if salesReportItem != null then salesReportItem.setVisible(isAdmin)
      )

  // === Navigation Bar Event Handlers ===
  @FXML
  def handleShowProfile(event: ActionEvent): Unit =
    MyApp.showProfileScreen()

  @FXML
  def handleShowHome(event: ActionEvent): Unit =
    MyApp.showMainScreen()

  @FXML
  def handleShowCart(event: ActionEvent): Unit =
    MyApp.showCart()

  @FXML
  def handleShowSalesReport(event: ActionEvent): Unit =
    if MyApp.isAdmin then
      MyApp.showSalesReport()
    else
      AlertUtil.showError("Access Denied", "Unauthorized", "Only Administrators can view sales reports.")

  @FXML
  def handleClose(event: ActionEvent): Unit =
    System.exit(0)

  @FXML
  def handleLogout(event: ActionEvent): Unit =
    MyApp.currentUser = None
    MyApp.showLoginScreen()

  @FXML
  def handleAbout(event: ActionEvent): Unit =
    MyApp.showHelpScreen()

end RootLayoutController