package sunway.view

import javafx.fxml.FXML
import sunway.MyApp

@FXML
class RootLayoutController():
  @FXML
  def handleClose(): Unit = System.exit(0)

  @FXML
  def handleAbout(): Unit =
    MyApp.mainController.get.changeText()
