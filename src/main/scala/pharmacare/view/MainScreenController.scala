package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.TextField
import javafx.scene.layout.FlowPane
import scalafx.Includes.*
import pharmacare.model.{Medication, MedicationDAO}
import javafx.scene.control.Button
import scalafx.scene.control.{Label, Button as ScalaButton}
import scalafx.scene.layout.{FlowPane as ScalaFlowPane, VBox as ScalaVBox}
import scalafx.scene.layout.{HBox, Priority}
import scalafx.scene.control.{Alert, ButtonType}
import scalafx.scene.control.Alert.AlertType
import scalafx.geometry.Pos
import pharmacare.MyApp
import scalafx.scene.image.{Image, ImageView}

class MainScreenController:

  @FXML
  var medicineGrid: FlowPane = _
  @FXML
  var searchField: TextField = _
  @FXML
  var addMedButton: Button = _


  @FXML
  def initialize(): Unit = {

    if !MyApp.isAdmin then
      // Hide add button if user is not admin
      addMedButton.visible = false
      addMedButton.managed = false
    refreshDisplay()
  }

  @FXML
  def handleAdd(): Unit =

    val okClicked = MyApp.showMedicationEditDialog(None)

    if okClicked then
      refreshDisplay()

  def refreshDisplay(): Unit =
    val sGrid = new ScalaFlowPane(medicineGrid)
    sGrid.children.clear()

    val allMeds = MedicationDAO.getAll()

    if allMeds.isEmpty then
      println("Database is still empty! Check MyApp.scala")
    else
      println(s" Fetched ${allMeds.length} medications from DB.")

    val searchText = if searchField.getText == null then "" else searchField.getText
    val keyword = searchText.toLowerCase

    val filtered = if keyword.isEmpty then
      allMeds
    else
      allMeds.filter(_.name.value.toLowerCase.contains(keyword))

    filtered.foreach(med => sGrid.children.add(createCard(med)))


  def handleSearch(): Unit =
    refreshDisplay()

  def createCard(med: Medication): ScalaVBox =
    new ScalaVBox:
      
      style = if MyApp.isAdmin then
        """
        -fx-background-color: white;
        -fx-padding: 15;
        -fx-background-radius: 15;
        -fx-border-color: #FFB8E0;
        -fx-border-radius: 15;
        -fx-effect: dropshadow(three-pass-box, rgba(190, 89, 133, 0.2), 10, 0, 0, 5);
        -fx-cursor: hand;
        """
      else
        """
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
        new ImageView:
          fitHeight = 100
          fitWidth = 100
          preserveRatio = true
          image =
            try
              val imgPath = s"/pharmacare/Images/products/${med.imagePath.value}"
              
              if getClass.getResource(imgPath) != null then
                new Image(getClass.getResource(imgPath).toExternalForm)
              else
                new Image(getClass.getResource("/pharmacare/Images/products/default.png").toExternalForm)
            catch
              case e: Exception => null
        ,
        
        new Label(med.name.value):
          style = "-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #BE5985;"
        ,
        new Label(s"RM ${med.price.value}"):
          style = "-fx-font-size: 14px; -fx-text-fill: #EC7FA9; -fx-font-weight: bold;"
        ,
        
        new HBox:
          spacing = 10
          alignment = Pos.Center
          children = List(
           
            new ScalaButton("Add to Cart"):
              style = "-fx-background-color: #EC7FA9; -fx-text-fill: white; -fx-background-radius: 10;"
              onAction = (e) =>
                println(s"Added ${med.name.value} to cart")
               
                e.consume()
            ,

            new ScalaButton("Delete"):
              style = "-fx-background-color: #FF4D4D; -fx-text-fill: white; -fx-background-radius: 10;"
              visible = MyApp.isAdmin 
              managed = MyApp.isAdmin 
              onAction = (e) =>
                e.consume() 
                val alert = new Alert(AlertType.Confirmation)
                alert.title = "Delete Medication"
                alert.headerText = s"Delete ${med.name.value}?"
                alert.contentText = "Are you sure? This cannot be undone."

                val result = alert.showAndWait()
                if result.contains(ButtonType.OK) then
               
                  MedicationDAO.delete(med.name.value)
                
                  refreshDisplay()
          )
      )

      if MyApp.isAdmin then
        onMouseClicked = (e) =>
          println(s"Editing ${med.name.value}...")
          val okClicked = MyApp.showMedicationEditDialog(Some(med))
          if okClicked then refreshDisplay()

end MainScreenController