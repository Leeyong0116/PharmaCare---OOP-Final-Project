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
 * Controller for the Main Dashboard (Product Catalog).
 * * Responsibilities:
 * 1. Displaying the product inventory in a responsive Grid.
 * 2. Implementing Role-Based Access Control (RBAC) to show/hide Admin features.
 * 3. Handling Pagination (Next, Prev, Jump to Page).
 * 4. Performing multi-field search filtering (Name, Brand, Category, Symptoms).
 */
class MainScreenController:

  // === FXML UI Components ===
  @FXML private var medicineGrid: FlowPane = _
  @FXML private var searchField: TextField = _

  // === ACTION BUTTONS (Admin Only) ===
  @FXML private var addMedButton: Button = _
  @FXML private var salesReportButton: Button = _

  // === PAGINATION UI ELEMENTS ===
  @FXML private var prevButton: Button = _
  @FXML private var nextButton: Button = _
  @FXML private var pageLabel: Label = _
  @FXML private var pageInput: TextField = _

  // === Pagination State ===
  var currentPage: Int = 0
  val itemsPerPage: Int = 16
  var currentTotalPages: Int = 1

  /**
   * Initializes the controller class.
   * This method runs automatically after the FXML is loaded.
   * It handles the initial RBAC check to toggle visibility of administrative buttons.
   */
  @FXML
  def initialize(): Unit =
    // RBAC Setup (Role-Based Access Control)
    if MyApp.isAdmin then
      // SHOW Admin Buttons
      if addMedButton != null then
        addMedButton.visible = true
        addMedButton.managed = true // managed=true ensures the button takes up layout space

      if salesReportButton != null then
        salesReportButton.visible = true
        salesReportButton.managed = true
    else
      // HIDE Admin Buttons for Customers
      if addMedButton != null then
        addMedButton.visible = false
        addMedButton.managed = false // managed=false removes the button from the layout flow completely

      if salesReportButton != null then
        salesReportButton.visible = false
        salesReportButton.managed = false

    // Load initial data
    refreshDisplay()

  // === Navigation Handlers ===

  @FXML
  def handleLogout(): Unit =
    MyApp.currentUser = None
    MyApp.showLoginScreen()

  @FXML
  def handleOrderHistory(): Unit = MyApp.showOrderHistoryScreen()

  @FXML
  def handleProfile(): Unit = MyApp.showProfileScreen()

  @FXML
  def handleViewCart(): Unit = MyApp.showCart()

  @FXML
  def handleViewReport(): Unit =
    if MyApp.isAdmin then MyApp.showSalesReport()
    else AlertUtil.showError("Access Denied", "Unauthorized", "Only administrators can view reports.")

  // === About Page Navigation ===
  @FXML
  def handleHelp(): Unit =
    MyApp.showHelpScreen()

  // === Pagination Handlers ===

  @FXML
  def handlePrev(): Unit =
    // Decrement page index only if not currently on the first page
    if currentPage > 0 then
      currentPage -= 1
      refreshDisplay()

  @FXML
  def handleNext(): Unit =
    // Increment page index only if not currently on the last page
    if currentPage < currentTotalPages - 1 then
      currentPage += 1
      refreshDisplay()

  /**
   * Handles the "Go" button click for direct page navigation.
   * Validates that the input is a number and falls within valid page ranges.
   */
  @FXML
  def handlePageJump(): Unit =
    val input = if pageInput.getText == null then "" else pageInput.getText.trim

    if input.isEmpty then return

    try
      val targetPage = input.toInt
      // Validate bounds (1 to TotalPages)
      if targetPage < 1 || targetPage > currentTotalPages then
        AlertUtil.showError("Invalid Page Number", "Page Out of Bounds", s"Please enter a page number between 1 and $currentTotalPages.")
      else
        // Convert 1-based user input to 0-based internal index
        currentPage = targetPage - 1
        refreshDisplay()
        pageInput.clear()
    catch
      case _: NumberFormatException =>
        AlertUtil.showError("Invalid Input", "Not a Number", "Please enter a valid numeric page number.")

  // === Search & Action Handlers ===

  @FXML
  def handleSearch(): Unit =
    // Reset to the first page whenever a new search is performed to avoid empty views
    currentPage = 0
    refreshDisplay()

  @FXML
  def handleAdd(): Unit =
    // Open the Edit Dialog in "Create Mode" (None passed as argument)
    if MyApp.showMedicationEditDialog(None) then refreshDisplay()

  @FXML
  def handleClear(): Unit =
    currentPage = 0
    searchField.text = ""
    if pageInput != null then pageInput.text = ""
    refreshDisplay()

  // === Display Logic ===

  /**
   * Refreshes the product grid display.
   * This core method handles:
   * 1. Data Fetching from DAO.
   * 2. Filtering logic (Search + Stock).
   * 3. Pagination calculations.
   * 4. Dynamic rendering of ProductCards.
   */
  def refreshDisplay(): Unit =
    val sGrid = new ScalaFlowPane(medicineGrid)
    sGrid.children.clear()

    // 1. Fetch & Filter Data
    val allMeds = MedicationDAO.getAll()
    // Only show items that are in stock
    val availableMeds = allMeds.filter(_.stock.value > 0)
    val searchText = if searchField.getText == null then "" else searchField.getText.trim.toLowerCase

    // Advanced Search Filter: Checks Name, Brand, Category, AND Symptoms
    val filteredList =
      if searchText.isEmpty then availableMeds
      else
        val keywords = searchText.split("\\s+") // Split input by spaces to allow multi-word search
        availableMeds.filter: m =>
          keywords.forall: k =>
            m.name.value.toLowerCase.contains(k) ||
              m.brand.value.toLowerCase.contains(k) ||
              m.category.value.toLowerCase.contains(k) ||
              m.symptoms.value.toLowerCase.split(",").exists(_.trim.contains(k))

    // 2. Pagination Logic
    val totalItems = filteredList.length
    // Calculate total pages required (rounding up)
    this.currentTotalPages = if totalItems == 0 then 1 else (totalItems - 1) / itemsPerPage + 1

    // Boundary Check: Ensure currentPage remains valid if the list size shrinks (e.g., after filtering)
    if currentPage >= currentTotalPages then currentPage = currentTotalPages - 1
    if currentPage < 0 then currentPage = 0

    // 3. Render Grid
    if filteredList.isEmpty then
      val noMatchLabel = new scalafx.scene.control.Label("No products found.")
      noMatchLabel.style = "-fx-font-size: 24px; -fx-text-fill: #BE5985; -fx-font-weight: bold; -fx-padding: 50;"
      sGrid.children.add(noMatchLabel)

      // Disable navigation buttons if no data
      pageLabel.text = "Page 0 of 0"
      prevButton.disable = true
      nextButton.disable = true
    else
      // Slice the list to get only the items for the current view
      val startIndex = currentPage * itemsPerPage
      val endIndex = Math.min(startIndex + itemsPerPage, totalItems)
      val medsForCurrentPage = filteredList.slice(startIndex, endIndex)

      // Instantiate a ProductCard for each medication and add to grid
      medsForCurrentPage.foreach: med =>
        val card = new ProductCard(med, () => refreshDisplay())
        sGrid.children.add(card)

      // Update Pagination UI Controls
      pageLabel.text = s"Page ${currentPage + 1} of $currentTotalPages"
      prevButton.disable = (currentPage == 0) // Disable "Prev" if on first page
      nextButton.disable = (currentPage >= currentTotalPages - 1) // Disable "Next" if on last page

end MainScreenController