package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.TextField
import javafx.scene.layout.FlowPane
import scalafx.Includes.*
import pharmacare.model.{Medication, Cart}
import javafx.scene.control.{Button, TextField, Label}
import scalafx.scene.control.{Button as ScalaButton, Label as ScalaLabel}
import scalafx.scene.layout.{FlowPane as ScalaFlowPane, VBox as ScalaVBox}
import scalafx.scene.layout.{HBox, Priority}
import scalafx.scene.control.{Alert, ButtonType}
import scalafx.scene.control.Alert.AlertType
import scalafx.geometry.Pos
import pharmacare.MyApp
import pharmacare.dao.MedicationDAO
import scalafx.scene.image.{Image, ImageView}
import scalafx.scene.control.Spinner

class MainScreenController:

  @FXML
  var medicineGrid: FlowPane = _
  @FXML
  var searchField: TextField = _
  @FXML
  var addMedButton: Button = _
  @FXML
  var prevButton: Button = _
  @FXML
  var nextButton: Button = _
  @FXML
  var pageLabel: Label = _

  var currentPage: Int = 0
  val itemsPerPage: Int = 25


  @FXML
  def initialize(): Unit = {

    if !MyApp.isAdmin then
      // Hide add button if user is not admin
      addMedButton.visible = false
      addMedButton.managed = false
    refreshDisplay()
  }

  @FXML
    // Handle button clicks
  def handlePrev(): Unit =
    if currentPage > 0 then
      currentPage -= 1
      refreshDisplay()

  @FXML
  def handleNext(): Unit =
    // Check if there are more items to display
    currentPage += 1
    refreshDisplay()

  @FXML
  def handleSearch(): Unit =
    currentPage = 0
    refreshDisplay()

  @FXML
  def handleAdd(): Unit =

    val okClicked = MyApp.showMedicationEditDialog(None)
    if okClicked then
      refreshDisplay()

  @FXML
    def handleClear(): Unit =
    currentPage = 0
    searchField.text = ""
    refreshDisplay()

  @FXML
  def handleViewCart(): Unit = {
    
    MyApp.showCart()
  }

  def refreshDisplay(): Unit =
    // Wrap the JavaFX FlowPane into a ScalaFX one to use easy manipulation methods
    val sGrid = new ScalaFlowPane(medicineGrid)
    sGrid.children.clear()

    // Fetch all records from the Database via DAO
    val allMeds = MedicationDAO.getAll()

    // Filter records based on the text in the search bar
    val searchText = if searchField.getText == null then "" else searchField.getText
    val keyword = searchText.toLowerCase
    val filteredList = if keyword.isEmpty then
      allMeds

    else
      allMeds.filter(_.name.value.toLowerCase.contains(keyword))

    if filteredList.isEmpty then

      val noMatchLabel = new ScalaLabel("No product match found"):
        style =
          """
              -fx-font-size: 24px;
              -fx-text-fill: #BE5985;
              -fx-font-weight: bold;
              -fx-padding: 50;
            """

      sGrid.children.add(noMatchLabel)


      pageLabel.text = "Page 0 of 0"
      prevButton.disable = true
      nextButton.disable = true


    // Calculation of Pagination Logic
    val totalItems = filteredList.length
    // Calculate total pages: e.g., 6 items with 5 per page = 2 pages
    val totalPages = if totalItems == 0 then 1 else (totalItems - 1) / itemsPerPage + 1

    // Safety check: ensure current page is not out of bounds after deletion or filtering
    if currentPage >= totalPages then currentPage = totalPages - 1
    if currentPage < 0 then currentPage = 0

    // Determine the 'slice' indices for the current page
    val startIndex = currentPage * itemsPerPage
    val endIndex = Math.min(startIndex + itemsPerPage, totalItems)

    // Slice the list to get only the 5 items for the current row
    val medsForCurrentPage = filteredList.slice(startIndex, endIndex)

    // Build and add card components to the grid
    medsForCurrentPage.foreach(med => sGrid.children.add(createCard(med)))

    // Update Pagination UI (Label and Button states)
    pageLabel.text = s"Page ${currentPage + 1} of $totalPages"

    // Disable navigation if there is no previous or next page available
    prevButton.disable = (currentPage == 0)
    nextButton.disable = (currentPage >= totalPages - 1)


  /**
   * Creates a visual 'Card' for a single medication item.
   */
  def createCard(med: Medication): ScalaVBox =

    val qtySpinner = new Spinner[Int](1, 100, 1)
    qtySpinner.editable = true
    qtySpinner.prefWidth = 80
    qtySpinner.style = "-fx-background-radius: 10; -fx-border-radius: 10;"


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

              val loadWidth = 200.0
              val loadHeight = 200.0

              val imgPath = s"/pharmacare/Images/products/${med.imagePath.value}"

              if getClass.getResource(imgPath) != null then
                //
                new Image(getClass.getResource(imgPath).toExternalForm, loadWidth, loadHeight, true, true, true)
              else

                new Image(getClass.getResource("/pharmacare/Images/products/default.png").toExternalForm, loadWidth, loadHeight, true, true, true)
            catch
              case e: Exception =>
                new Image(getClass.getResource("/pharmacare/Images/products/default.png").toExternalForm, 200, 200, true, true, true)
        ,
        new ScalaLabel(med.name.value):
          style = "-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #BE5985;"
        ,
        new ScalaLabel(s"RM ${med.price.value}"):
          style = "-fx-font-size: 14px; -fx-text-fill: #EC7FA9; -fx-font-weight: bold;"
        ,

        // Qty Button
        new HBox:
          alignment = Pos.Center
          spacing = 10
          children = List(
            new ScalaLabel("Qty:"):
              style = "-fx-text-fill: #888888;"
            ,
            qtySpinner
          )
        ,
        new HBox:
          spacing = 10
          alignment = Pos.Center
          children = List(

            new ScalaButton("Add to Cart"):
              style = "-fx-background-color: #EC7FA9; -fx-text-fill: white; -fx-background-radius: 10;"
              onAction = (e) =>

                // get quantity from spinner
                val quantity = qtySpinner.value.value

                (1 to quantity).foreach { _ =>
                  Cart.addItem(med)
                }

                println(s"Added $quantity x ${med.name.value}")

                // pop up alert
                new Alert(AlertType.Information){
                  initOwner(MyApp.stage)
                  title = "Success"
                  headerText = "Added to Cart"
                  contentText = s"$quantity unit(s) of ${med.name.value} added."
                }.showAndWait()

                // reset to 1
                qtySpinner.valueFactory.value.setValue(1)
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