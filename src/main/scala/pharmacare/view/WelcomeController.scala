package pharmacare.view

import javafx.fxml.FXML
import pharmacare.MyApp

@FXML
class WelcomeController():

  @FXML
  def handleStart(): Unit =
    println("Start button pressed")
    MyApp.showMainScreen()

