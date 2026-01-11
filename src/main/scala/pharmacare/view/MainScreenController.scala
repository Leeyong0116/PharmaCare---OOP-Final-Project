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

  // UI Components linked via FXML
  @FXML private var medicineGrid: FlowPane = _
  @FXML private var searchField: TextField = _
  @FXML private var addMedButton: Button = _
  @FXML private var userMenuButton: MenuButton = _

  // === PAGINATION UI ELEMENTS ===
  @FXML private var prevButton: Button = _
  @FXML private var nextButton: Button = _
  @FXML private var pageLabel: Label = _
  @FXML private var pageInput: TextField = _

  // Pagination State
  var currentPage: Int = 0
  val itemsPerPage: Int = 16
  var currentTotalPages: Int = 1

  @FXML
  def initialize(): Unit =
    // RBAC Setup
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
   * This method performs validation to ensure the input is:
   * 1. A valid integer.
   * 2. Within the bounds of the current total pages.
   */
  @FXML
  def handlePageJump(): Unit =
    // Sanitize input to avoid null pointer exceptions
    val input = if pageInput.getText == null then "" else pageInput.getText.trim

    if input.isEmpty then
      return // Ignore empty inputs

    try
      val targetPage = input.toInt

      // Validate that the requested page is within the 1 to TotalPages range
      if targetPage < 1 || targetPage > currentTotalPages then
        AlertUtil.showError(
          "Invalid Page Number",
          "Page Out of Bounds",
          s"Please enter a page number between 1 and $currentTotalPages."
        )
      else
        // Success: Update state.
        // Convert the 1-based user input (Human friendly) to a 0-based index (Array friendly).
        currentPage = targetPage - 1
        refreshDisplay()
        pageInput.clear() // Clear the input field to indicate success

    catch
      case _: NumberFormatException =>
        AlertUtil.showError(
          "Invalid Input",
          "Not a Number",
          "Please enter a valid numeric page number."
        )

  // === About Page Navigation ===
  @FXML
  def handleHelp(): Unit =
    MyApp.showHelpScreen()

  // === Search & Action Handlers ===

  @FXML
  def handleSearch(): Unit =
    // Reset to the first page whenever a new search is performed
    currentPage = 0
    refreshDisplay()

  @FXML
  def handleAdd(): Unit =
    if MyApp.showMedicationEditDialog(None) then refreshDisplay()

  @FXML
  def handleClear(): Unit =
    currentPage = 0
    searchField.text = ""
    if pageInput != null then pageInput.text = ""
    refreshDisplay()

  // === Display Logic ===

  def refreshDisplay(): Unit =
    val sGrid = new ScalaFlowPane(medicineGrid)
    sGrid.children.clear()

    // 1. Fetch & Filter Data
    val allMeds = MedicationDAO.getAll()
    val availableMeds = allMeds.filter(_.stock.value > 0)
    val searchText = if searchField.getText == null then "" else searchField.getText.trim.toLowerCase

    val filteredList =
      if searchText.isEmpty then availableMeds
      else
        val keywords = searchText.split("\\s+")
        availableMeds.filter: m =>
          keywords.forall: k =>
            m.name.value.toLowerCase.contains(k) ||
              m.brand.value.toLowerCase.contains(k) ||
              m.category.value.toLowerCase.contains(k) ||
              m.symptoms.value.toLowerCase.split(",").exists(_.trim.contains(k))

    // 2. Pagination Logic
    val totalItems = filteredList.length

    // Calculate total pages based on filtered results.
    // Logic: (total - 1) / itemsPerPage + 1 ensures correct rounding up for partial pages.
    this.currentTotalPages = if totalItems == 0 then 1 else (totalItems - 1) / itemsPerPage + 1

    // Boundary Check: Ensure currentPage remains valid if the list size shrinks (e.g., after filtering)
    if currentPage >= currentTotalPages then currentPage = currentTotalPages - 1
    if currentPage < 0 then currentPage = 0

    // 3. Render Grid
    if filteredList.isEmpty then
      val noMatchLabel = new scalafx.scene.control.Label("No products found.")
      noMatchLabel.style = "-fx-font-size: 24px; -fx-text-fill: #BE5985; -fx-font-weight: bold; -fx-padding: 50;"
      sGrid.children.add(noMatchLabel)

      // Disable navigation if no data
      pageLabel.text = "Page 0 of 0"
      prevButton.disable = true
      nextButton.disable = true
    else
      // Slice the list to get only the items for the current view
      val startIndex = currentPage * itemsPerPage
      val endIndex = Math.min(startIndex + itemsPerPage, totalItems)
      val medsForCurrentPage = filteredList.slice(startIndex, endIndex)

      medsForCurrentPage.foreach: med =>
        val card = new ProductCard(med, () => refreshDisplay())
        sGrid.children.add(card)

      // Update Pagination UI Controls
      pageLabel.text = s"Page ${currentPage + 1} of $currentTotalPages"
      prevButton.disable = (currentPage == 0) // Disable "Prev" if on first page
      nextButton.disable = (currentPage >= currentTotalPages - 1) // Disable "Next" if on last page

end MainScreenController