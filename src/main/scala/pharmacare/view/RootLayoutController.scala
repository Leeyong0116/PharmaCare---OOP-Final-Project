package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.MenuBar
import javafx.scene.input.MouseEvent
import javafx.event.ActionEvent
import pharmacare.MyApp
import pharmacare.util.AlertUtil
import scalafx.Includes.*


class RootLayoutController:

  @FXML var menuBar: MenuBar = _

  @FXML
  def initialize(): Unit = {

    if (menuBar != null) {
      menuBar.addEventFilter(MouseEvent.MOUSE_PRESSED, (event: MouseEvent) => {

        if (MyApp.currentUser.isEmpty) {

          event.consume()

          AlertUtil.showWarning(
            "Restricted Access",
            "Login Required",
            "Please sign in to use the menu functions."
          )
        }
      })
    }
  }

  // navigation bar handlers


  @FXML
  def handleShowHome(event: ActionEvent): Unit = {
    println("Navigating to Home...")
    MyApp.showMainScreen()
  }


  @FXML
  def handleShowCart(event: ActionEvent): Unit = {
    println("Navigating to Cart...")
    MyApp.showCart()
  }


  @FXML
  def handleClose(event: ActionEvent): Unit = System.exit(0)

  @FXML
  def handleLogout(event: ActionEvent): Unit = {
    println("User logged out.")
    MyApp.currentUser = None
    MyApp.showLoginScreen()
  }

  @FXML
  def handleAbout(event: ActionEvent): Unit = {
    println("Opening Help/About page...")
    MyApp.showHelpScreen()
  }
end RootLayoutController