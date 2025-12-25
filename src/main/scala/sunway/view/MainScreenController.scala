package sunway.view

import javafx.fxml.FXML
import javafx.scene.control.{TextField}
import javafx.scene.layout.{FlowPane}
import scalafx.Includes._
import sunway.model.Medication
import scalafx.scene.control.{Label, Button}
import scalafx.scene.layout.{VBox => ScalaVBox, FlowPane => ScalaFlowPane}
import scalafx.geometry.Pos
import sunway.MyApp

class MainScreenController {


  @FXML
  var medicineGrid: FlowPane = _
  @FXML
  var searchField: TextField = _


  @FXML

    // Called by the FXMLLoader when initialization is complete.
  def initialize(): Unit = {
    refreshDisplay()
  }

  @FXML

  def handleAdd(): Unit = {

    val okClicked = MyApp.showMedicationEditDialog(none)

    if okClicked then
      refreshDisplay()

  }
  
  def refreshDisplay(): Unit = {

    val sGrid = new ScalaFlowPane(medicineGrid)
    sGrid.children.clear()

    val allMeds = Medication.getAllMedications

    if (allMeds.isEmpty) {
      println("Database is still empty! Check MyApp.scala")
    } else {
      println(s" Fetched ${allMeds.length} medications from DB.")
    }

    
    val keyword = if (searchField.getText == null) "" else searchField.getText.toLowerCase
    val filtered = if (keyword.isEmpty) {
      allMeds
    } else {
      allMeds.filter(_.name.value.toLowerCase.contains(keyword))
    }

    filtered.foreach { med =>
      sGrid.children.add(createCard(med))
    }
  }
  
  def handleSearch(): Unit = {
    refreshDisplay()
  }
  
  def createCard(med: Medication): ScalaVBox = {
    new ScalaVBox() {
      style = """
        -fx-background-color: white;
        -fx-padding: 15;
        -fx-background-radius: 15;
        -fx-border-color: #FFB8E0;
        -fx-border-radius: 15;
        -fx-effect: dropshadow(three-pass-box, rgba(190, 89, 133, 0.2), 10, 0, 0, 5);
      """
      prefWidth = 200
      spacing = 10
      alignment = Pos.Center

      children = List(
        new Label(med.name.value) {
          style = "-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #BE5985;"
        },
        new Label("RM " + med.price.value.toString) {
          style = "-fx-font-size: 14px; -fx-text-fill: #EC7FA9; -fx-font-weight: bold;"
        },
        new Button("Add to Cart") {
          style = "-fx-background-color: #EC7FA9; -fx-text-fill: white; -fx-background-radius: 10;"
        }
      )
    }
  }
}