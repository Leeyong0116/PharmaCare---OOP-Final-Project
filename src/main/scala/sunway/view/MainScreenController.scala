package sunway.view

import javafx.fxml.FXML
import javafx.scene.control.Label
import scalafx.Includes.*
@FXML
class MainScreenController():

  @FXML
  private var mylabel: Label = _

  @FXML
  def initialize() : Unit =
    mylabel.text()= "Hello World!"


  def changeText(): Unit =
    mylabel.text() = "Hello ScalaFX!"
