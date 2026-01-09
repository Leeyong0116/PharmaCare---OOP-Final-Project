package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.TextField
import javafx.scene.layout.FlowPane
import scalafx.Includes.*
import pharmacare.model.{Cart, Medication}
import javafx.scene.control.{Button, Label, TextField}
import scalafx.scene.control.{Button as ScalaButton, Label as ScalaLabel}
import scalafx.scene.layout.{FlowPane as ScalaFlowPane, VBox as ScalaVBox}
import scalafx.scene.layout.{HBox, Priority}
import scalafx.geometry.Pos
import pharmacare.MyApp
import pharmacare.dao.MedicationDAO
import pharmacare.util.{AlertUtil, CartUtil, FormatUtil, ImageUtil}
import scalafx.scene.image.{Image, ImageView}
import scalafx.scene.control.Spinner

class MainScreenController:

  @FXML var medicineGrid: FlowPane = _
  @FXML var searchField: TextField = _
  @FXML var addMedButton: Button = _
  @FXML var prevButton: Button = _
  @FXML var nextButton: Button = _
  @FXML var pageLabel: Label = _

  var currentPage: Int = 0
  val itemsPerPage: Int = 20

  @FXML
  def initialize(): Unit =
    if !MyApp.isAdmin then
      addMedButton.visible = false
      addMedButton.managed = false
    refreshDisplay()

  @FXML def handleLogout(): Unit = { MyApp.currentUser = None; MyApp.showLoginScreen() }
  @FXML def handleOrderHistory(): Unit = MyApp.showOrderHistoryScreen()
  @FXML def handleProfile(): Unit = MyApp.showProfileScreen()
  @FXML def handlePrev(): Unit = { if currentPage > 0 then currentPage -= 1; refreshDisplay() }
  @FXML def handleNext(): Unit = { currentPage += 1; refreshDisplay() }
  @FXML def handleSearch(): Unit = { currentPage = 0; refreshDisplay() }
  @FXML def handleAdd(): Unit = { if MyApp.showMedicationEditDialog(None) then refreshDisplay() }
  @FXML def handleClear(): Unit = { currentPage = 0; searchField.text = ""; refreshDisplay() }
  @FXML def handleViewCart(): Unit = MyApp.showCart()

  def refreshDisplay(): Unit =
    val sGrid = new ScalaFlowPane(medicineGrid)
    sGrid.children.clear()

    val allMeds = MedicationDAO.getAll()
    val availableMeds = allMeds.filter(_.stock.value > 0)
    val searchText = if searchField.getText == null then "" else searchField.getText.toLowerCase

    
    val filteredList = if searchText.isEmpty then availableMeds else availableMeds.filter { m =>
      m.name.value.toLowerCase.contains(searchText) ||
        m.brand.value.toLowerCase.contains(searchText) ||
        m.category.value.toLowerCase.contains(searchText) ||
        m.symptoms.value.toLowerCase.contains(searchText) // <-- 推荐核心
    }

    if filteredList.isEmpty then
      val noMatchLabel = new ScalaLabel("No products found.")
      noMatchLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #BE5985; -fx-padding: 50;")
      sGrid.children.add(noMatchLabel)
      pageLabel.text = "Page 0 of 0"
      prevButton.disable = true
      nextButton.disable = true
    else
      val totalItems = filteredList.length
      val totalPages = if totalItems == 0 then 1 else (totalItems - 1) / itemsPerPage + 1
      if currentPage >= totalPages then currentPage = totalPages - 1
      if currentPage < 0 then currentPage = 0

      val startIndex = currentPage * itemsPerPage
      val endIndex = Math.min(startIndex + itemsPerPage, totalItems)

      filteredList.slice(startIndex, endIndex).foreach(med => sGrid.children.add(createCard(med)))

      pageLabel.text = s"Page ${currentPage + 1} of $totalPages"
      prevButton.disable = (currentPage == 0)
      nextButton.disable = (currentPage >= totalPages - 1)

  def createCard(med: Medication): ScalaVBox =
    val qtySpinner = new Spinner[Int](1, 100, 1)
    qtySpinner.editable = true
    qtySpinner.prefWidth = 80
    qtySpinner.styleClass.add("qty-spinner")
    qtySpinner.onMouseClicked = e => e.consume() 

    new ScalaVBox:
      prefWidth = 200
      styleClass.add("product-card")
      style = "-fx-cursor: hand;"
      onMouseClicked = e => MyApp.showProductDetail(med) 

      children = List(
        new ImageView {
          fitHeight = 100; fitWidth = 100; preserveRatio = true
          image = ImageUtil.loadProductImage(med.imagePath.value)
        },
        new ScalaLabel(med.name.value) { styleClass.add("card-title") },
        new ScalaLabel(FormatUtil.formatPrice(med.price.value)) { styleClass.add("card-price") },
        new ScalaLabel(s"Stock: ${med.stock.value}") { styleClass.add("card-stock") },
        new HBox {
          alignment = Pos.Center; spacing = 10
          children = List(new ScalaLabel("Qty:") { styleClass.add("card-label") }, qtySpinner)
        },
        new HBox {
          spacing = 10; alignment = Pos.Center
          children = List(
            new ScalaButton("Add to Cart") {
              styleClass.add("btn-add-cart")
              onMouseClicked = e => e.consume()
              onAction = e => {
                CartUtil.handleAddToCart(med, qtySpinner.value.value) {
                  qtySpinner.valueFactory.value.setValue(1); refreshDisplay()
                }
                e.consume()
              }
            },
            new ScalaButton("Delete") {
              styleClass.add("btn-delete")
              visible = MyApp.isAdmin; managed = MyApp.isAdmin
              onMouseClicked = e => e.consume()
              onAction = e => {
                if AlertUtil.showConfirmation("Delete", s"Delete ${med.name.value}?", "Sure?") then
                  MedicationDAO.delete(med.name.value); refreshDisplay()
                e.consume()
              }
            }
          )
        },
        
        new ScalaButton("Edit Product") {
          style = "-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 10;"
          visible = MyApp.isAdmin; managed = MyApp.isAdmin
          onMouseClicked = e => e.consume()
          onAction = e => {
            if MyApp.showMedicationEditDialog(Some(med)) then refreshDisplay()
            e.consume()
          }
        }
      )

end MainScreenController