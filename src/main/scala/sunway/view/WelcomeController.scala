package sunway.view

import javafx.fxml.FXML
import sunway.MyApp

@FXML
class WelcomeController():

  @FXML
  def handleStart(): Unit =
    println("Start button pressed")
    MyApp.showMainScreen()

