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

/**
 * Controller class for the Main Dashboard (Product Catalog).
 * Manages product display, pagination, searching, and role-based UI adjustments.
 */
class MainScreenController:

  // UI Components linked via FXML
  @FXML private var medicineGrid: FlowPane = _
  @FXML private var searchField: TextField = _
  @FXML private var addMedButton: Button = _
  @FXML private var prevButton: Button = _
  @FXML private var nextButton: Button = _
  @FXML private var pageLabel: Label = _
  @FXML private var userMenuButton: MenuButton = _

  // Pagination State
  var currentPage: Int = 0
  val itemsPerPage: Int = 25

  /**
   * Initializes the controller class.
   * Configures visibility of admin-only controls and sets up the initial display.
   */
  @FXML
  def initialize(): Unit =
    // Role-based Access Control (RBAC)
    if MyApp.isAdmin then
      // Enable "Add Medication" button for Admins
      if addMedButton != null then
        addMedButton.visible = true
        addMedButton.managed = true

      // Dynamically add "Sales Report" option to the User Menu for Admins
      if userMenuButton != null then
        val reportItem = new MenuItem("Sales Report")
        reportItem.setStyle("-fx-font-weight: bold; -fx-text-fill: #2980b9;")
        reportItem.setOnAction(_ => MyApp.showSalesReport())
        userMenuButton.getItems.add(0, reportItem)
    else
      // Hide administrative controls for regular Customers
      if addMedButton != null then
        addMedButton.visible = false
        addMedButton.managed = false

    // Load initial data
    refreshDisplay()

  // === Navigation Handlers ===

  @FXML
  def handleLogout(): Unit =
    MyApp.currentUser = None
    MyApp.showLoginScreen()

  @FXML
  def handleOrderHistory(): Unit =
    MyApp.showOrderHistoryScreen()

  @FXML
  def handleProfile(): Unit =
    MyApp.showProfileScreen()

  @FXML
  def handleViewCart(): Unit =
    MyApp.showCart()

  @FXML
  def handleViewReport(): Unit =
    if MyApp.isAdmin then
      MyApp.showSalesReport()
    else
      AlertUtil.showError("Access Denied", "Unauthorized", "Only administrators can view reports.")

  // === Pagination Handlers ===

  @FXML
  def handlePrev(): Unit =
    if currentPage > 0 then
      currentPage -= 1
      refreshDisplay()

  @FXML
  def handleNext(): Unit =
    currentPage += 1
    refreshDisplay()

  // === Search & Action Handlers ===

  @FXML
  def handleSearch(): Unit =
    // Reset to first page on new search
    currentPage = 0
    refreshDisplay()

  @FXML
  def handleAdd(): Unit =
    // Open dialog and refresh grid if a new item was added
    if MyApp.showMedicationEditDialog(None) then refreshDisplay()

  @FXML
  def handleClear(): Unit =
    currentPage = 0
    searchField.text = ""
    refreshDisplay()

  /**
   * Refreshes the product grid display.
   * This method handles:
   * 1. Fetching data from the DAO.
   * 2. Filtering based on stock availability and search keywords.
   * 3. Calculating pagination logic.
   * 4. Rendering ProductCard components for the current page.
   */
  def refreshDisplay(): Unit =
    // Wrap JavaFX FlowPane in ScalaFX wrapper for easier child management
    val sGrid = new ScalaFlowPane(medicineGrid)
    sGrid.children.clear()

    // 1. Data Fetching & Stock Filtering
    val allMeds = MedicationDAO.getAll()
    val availableMeds = allMeds.filter(_.stock.value > 0)

    val searchText = if searchField.getText == null then "" else searchField.getText.trim.toLowerCase

    // 2. Advanced Search Filtering
    val filteredList =
      if searchText.isEmpty then
        availableMeds
      else
        val keywords = searchText.split("\\s+")

        // Multi-field matching: Name, Brand, Category, or Symptoms
        availableMeds.filter: m =>
          keywords.forall: k =>
            m.name.value.toLowerCase.contains(k) ||
              m.brand.value.toLowerCase.contains(k) ||
              m.category.value.toLowerCase.contains(k) ||
              // Check individual symptoms in the CSV string
              m.symptoms.value.toLowerCase.split(",").exists(_.trim.contains(k))

    // 3. UI Rendering & Pagination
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

      // Boundary checks
      if currentPage >= totalPages then currentPage = totalPages - 1
      if currentPage < 0 then currentPage = 0

      val startIndex = currentPage * itemsPerPage
      val endIndex = Math.min(startIndex + itemsPerPage, totalItems)

      // Slice the list for the current page
      val medsForCurrentPage = filteredList.slice(startIndex, endIndex)

      // Generate Product Cards
      medsForCurrentPage.foreach: med =>
        // Pass a callback to refresh display if an item is edited/deleted inside the card
        val card = new ProductCard(med, () => refreshDisplay())
        sGrid.children.add(card)

      // Update Pagination Controls
      pageLabel.text = s"Page ${currentPage + 1} of $totalPages"
      prevButton.disable = (currentPage == 0)
      nextButton.disable = (currentPage >= totalPages - 1)

end MainScreenController