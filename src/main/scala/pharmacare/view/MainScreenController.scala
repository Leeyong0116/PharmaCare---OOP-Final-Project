package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, Label, TextField, MenuButton, MenuItem}
import javafx.scene.layout.FlowPane
import scalafx.Includes.*
import scalafx.scene.layout.FlowPane as ScalaFlowPane
import pharmacare.model.Medication
import pharmacare.MyApp
import pharmacare.dao.MedicationDAO
import pharmacare.util.AlertUtil
import pharmacare.view.components.ProductCard

class MainScreenController:

  @FXML var medicineGrid: FlowPane = _
  @FXML var searchField: TextField = _
  @FXML var addMedButton: Button = _
  @FXML var prevButton: Button = _
  @FXML var nextButton: Button = _
  @FXML var pageLabel: Label = _
  @FXML var userMenuButton: MenuButton = _

  var currentPage: Int = 0
  val itemsPerPage: Int = 25

  @FXML
  def initialize(): Unit =

    if MyApp.isAdmin then

      if addMedButton != null then
        addMedButton.visible = true
        addMedButton.managed = true

      if userMenuButton != null then
        val reportItem = new MenuItem("Sales Report")
        reportItem.setStyle("-fx-font-weight: bold; -fx-text-fill: #2980b9;")


        reportItem.setOnAction(_ => MyApp.showSalesReport())


        userMenuButton.getItems.add(0, reportItem)

    else

      if addMedButton != null then
        addMedButton.visible = false
        addMedButton.managed = false

    refreshDisplay()

  @FXML def handleLogout(): Unit = { MyApp.currentUser = None; MyApp.showLoginScreen() }
  @FXML def handleOrderHistory(): Unit = MyApp.showOrderHistoryScreen()
  @FXML def handleProfile(): Unit = MyApp.showProfileScreen()

  @FXML def handlePrev(): Unit = {
    if currentPage > 0 then
      currentPage -= 1
      refreshDisplay()
  }

  @FXML def handleNext(): Unit = {
    currentPage += 1
    refreshDisplay()
  }

  @FXML def handleSearch(): Unit = {
    currentPage = 0
    refreshDisplay()
  }

  @FXML def handleAdd(): Unit = {

    if MyApp.showMedicationEditDialog(None) then refreshDisplay()
  }

  @FXML def handleClear(): Unit = {
    currentPage = 0
    searchField.text = ""
    refreshDisplay()
  }

  @FXML def handleViewCart(): Unit = MyApp.showCart()

  @FXML
  def handleViewReport(): Unit =
    // Scala 3: if-then-else syntax without parentheses around condition (optional but idiomatic)
    if MyApp.isAdmin then
      MyApp.showSalesReport()
    else
      AlertUtil.showError("Access Denied", "Unauthorized", "Only administrators can view reports.")

  def refreshDisplay(): Unit =
    val sGrid = new ScalaFlowPane(medicineGrid)
    sGrid.children.clear()

    val allMeds = MedicationDAO.getAll()
    val availableMeds = allMeds.filter(_.stock.value > 0)

    val searchText = if searchField.getText == null then "" else searchField.getText.trim.toLowerCase

    //  filter list based on search criteria
    val filteredList = if searchText.isEmpty then availableMeds else {

      val keywords = searchText.split("\\s+")

      availableMeds.filter { m =>

        keywords.forall { k =>
          m.name.value.toLowerCase.contains(k) ||
            m.brand.value.toLowerCase.contains(k) ||
            m.category.value.toLowerCase.contains(k) ||
            //  optimization: check symptoms first, then form, then description
            m.symptoms.value.toLowerCase.split(",").exists(_.trim.contains(k))
        }
      }
    }

    if filteredList.isEmpty then
      val noMatchLabel = new scalafx.scene.control.Label("No products found.")
      noMatchLabel.style = "-fx-font-size: 24px; -fx-text-fill: #BE5985; -fx-font-weight: bold; -fx-padding: 50;"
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
      val medsForCurrentPage = filteredList.slice(startIndex, endIndex)

      medsForCurrentPage.foreach { med =>

        val card = new ProductCard(med, () => refreshDisplay())
        sGrid.children.add(card)
      }


      pageLabel.text = s"Page ${currentPage + 1} of $totalPages"
      prevButton.disable = (currentPage == 0)
      nextButton.disable = (currentPage >= totalPages - 1)

end MainScreenController