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
import pharmacare.util.{AlertUtil, ImageUtil, FormatUtil}
import scalafx.scene.image.{Image, ImageView}
import scalafx.scene.control.Spinner
import pharmacare.view.ProfileScreenController

class MainScreenController:

  @FXML var medicineGrid: FlowPane = _
  @FXML var searchField: TextField = _
  @FXML var addMedButton: Button = _
  @FXML var prevButton: Button = _
  @FXML var nextButton: Button = _
  @FXML var pageLabel: Label = _

  var currentPage: Int = 0
  val itemsPerPage: Int = 25

  @FXML
  def initialize(): Unit = {
    // Check Admin permissions to hide/show specific controls
    if !MyApp.isAdmin then
      addMedButton.visible = false
      addMedButton.managed = false
    refreshDisplay()
  }


  @FXML
  def handleLogout(): Unit = {
    println("User logged out.")
    MyApp.currentUser = None
    MyApp.showLoginScreen()
  }

  @FXML
  def handleOrderHistory(): Unit = {
    println("Navigating to Order History Page...")
    MyApp.showOrderHistoryScreen()
  }


  @FXML
  def handleProfile(): Unit = {
    println("Navigating to Profile Page...")
    MyApp.showProfileScreen()
  }

  // Navigation & Actions

  @FXML
  def handlePrev(): Unit =
    if currentPage > 0 then
      currentPage -= 1
      refreshDisplay()

  @FXML
  def handleNext(): Unit =
    currentPage += 1
    refreshDisplay()

  @FXML
  def handleSearch(): Unit =
    currentPage = 0
    refreshDisplay()

  @FXML
  def handleAdd(): Unit =
    val okClicked = MyApp.showMedicationEditDialog(None)
    if okClicked then refreshDisplay()

  @FXML
  def handleClear(): Unit =
    currentPage = 0
    searchField.text = ""
    refreshDisplay()

  @FXML
  def handleViewCart(): Unit = {
    MyApp.showCart()
  }



  // Core Display Logic =

  def refreshDisplay(): Unit =
    val sGrid = new ScalaFlowPane(medicineGrid)
    sGrid.children.clear()

    // Fetch all medications from the database
    val allMeds = MedicationDAO.getAll()

    // Filter out products with 0 stock (Requirement: Remove if zero quantity)
    val availableMeds = allMeds.filter(_.stock.value > 0)

    //  Filter based on Search Keyword
    val searchText = if searchField.getText == null then "" else searchField.getText
    val keyword = searchText.toLowerCase

    val filteredList = if keyword.isEmpty then
      availableMeds
    else
      availableMeds.filter(_.name.value.toLowerCase.contains(keyword))

    //  Handle Empty Results
    if filteredList.isEmpty then
      val noMatchLabel = new ScalaLabel("No products available"):
        style = "-fx-font-size: 24px; -fx-text-fill: #BE5985; -fx-font-weight: bold; -fx-padding: 50;"
      sGrid.children.add(noMatchLabel)
      pageLabel.text = "Page 0 of 0"
      prevButton.disable = true
      nextButton.disable = true

    //Calculate Pagination
    val totalItems = filteredList.length
    val totalPages = if totalItems == 0 then 1 else (totalItems - 1) / itemsPerPage + 1

    // Safety check for page bounds
    if currentPage >= totalPages then currentPage = totalPages - 1
    if currentPage < 0 then currentPage = 0

    val startIndex = currentPage * itemsPerPage
    val endIndex = Math.min(startIndex + itemsPerPage, totalItems)
    val medsForCurrentPage = filteredList.slice(startIndex, endIndex)

    //  Generate Product Cards
    medsForCurrentPage.foreach(med => sGrid.children.add(createCard(med)))

    // Update UI Controls
    pageLabel.text = s"Page ${currentPage + 1} of $totalPages"
    prevButton.disable = (currentPage == 0)
    nextButton.disable = (currentPage >= totalPages - 1)


  /**
   * Creates a visual 'Card' for a single medication item.
   */
  def createCard(med: Medication): ScalaVBox =

    // Initialize Quantity Spinner
    val qtySpinner = new Spinner[Int](1, 100, 1)
    qtySpinner.editable = true
    qtySpinner.prefWidth = 80
    qtySpinner.styleClass.add("qty-spinner")

    // Build the Card Container
    new ScalaVBox:
      prefWidth = 200
      styleClass.add("product-card")

      children = List(
        // Product Image
        new ImageView:
          fitHeight = 100
          fitWidth = 100
          preserveRatio = true
          image = ImageUtil.loadProductImage(med.imagePath.value)
        ,
        // Product Name
        new ScalaLabel(med.name.value):
          styleClass.add("card-title")
        ,
        //Product Price
        new ScalaLabel(FormatUtil.formatPrice(med.price.value)):
          styleClass.add("card-price")
        ,
        // Stock Label
        new ScalaLabel(s"Stock: ${med.stock.value}"):
          styleClass.add("card-stock")
        ,

        // Quantity Selector Row
        new HBox:
          alignment = Pos.Center
          spacing = 10
          children = List(
            new ScalaLabel("Qty:"):
              styleClass.add("card-label")
            ,
            qtySpinner
          )
        ,

        //Action Buttons Row
        new HBox:
          spacing = 10
          alignment = Pos.Center
          children = List(

            // Add to Cart Button
            new ScalaButton("Add to Cart"):
              styleClass.add("btn-add-cart")
              onAction = (e) =>
                val requestQty = qtySpinner.value.value
                val currentStock = med.stock.value

                //Check Stock Availability
                if (requestQty > currentStock) then
                  AlertUtil.showWarning(
                    "Out of Stock",
                    "Insufficient Quantity",
                    s"Only $currentStock unit(s) left. Please choose less."
                  )
                else
                  //Process Purchase
                  (1 to requestQty).foreach { _ => Cart.addItem(med) }

                  //Deduct Stock from Database
                  med.stock.value = currentStock - requestQty
                  MedicationDAO.save(med)

                  println(s"Added $requestQty, Stock left: ${med.stock.value}")

                  AlertUtil.showInformation(
                    "Success",
                    "Added to Cart",
                    s"$requestQty unit(s) of ${med.name.value} added."
                  )

                  qtySpinner.valueFactory.value.setValue(1)

                  // Refresh UI (Update stock display / Remove if 0)
                  refreshDisplay()

                e.consume()
            ,

            // delete button
            new ScalaButton("Delete"):
              styleClass.add("btn-delete")
              visible = MyApp.isAdmin
              managed = MyApp.isAdmin
              onAction = (e) =>
                e.consume()
                if AlertUtil.showConfirmation("Delete Medication", s"Delete ${med.name.value}?", "Are you sure? This cannot be undone.") then
                  MedicationDAO.delete(med.name.value)
                  refreshDisplay()
          )
      )

      //  Edit Handler (Admin Only)
      if MyApp.isAdmin then
        onMouseClicked = (e) =>
          val okClicked = MyApp.showMedicationEditDialog(Some(med))
          if okClicked then refreshDisplay()

end MainScreenController