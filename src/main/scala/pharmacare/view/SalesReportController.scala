package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, ListView, ComboBox}
import javafx.scene.chart.{BarChart, XYChart, CategoryAxis, NumberAxis}
import pharmacare.MyApp
import pharmacare.dao.{OrderDAO, MedicationDAO}
import pharmacare.model.{Order, OrderItem}
import pharmacare.util.FormatUtil
import java.time.format.DateTimeFormatter
import java.time.LocalDateTime
import java.time.Month
import scala.jdk.CollectionConverters.*

/**
 * Controller class for the Sales Report Dashboard.
 * Responsible for aggregating sales data, generating analytical charts,
 * and displaying inventory status.
 */
class SalesReportController:

  // === FXML UI Components ===
  @FXML var salesDayLabel: Label = _
  @FXML var salesMonthLabel: Label = _
  @FXML var salesYearLabel: Label = _
  @FXML var yearComboBox: ComboBox[Int] = _

  // Graphs
  @FXML var yearlyChart: BarChart[String, Number] = _

  // Lists
  @FXML var lowStockList: ListView[String] = _
  @FXML var topSellingList: ListView[String] = _

  // Date Formatter for parsing database timestamps
  private val dbFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

  // In-memory data caches to minimize database I/O latency
  private var allOrdersCache: List[Order] = List()
  private var allOrderItemsCache: List[OrderItem] = List()

  /**
   * Initializes the controller class.
   * Loads all required data from the database into memory and sets up the initial view.
   */
  @FXML
  def initialize(): Unit =
    // 1. Retrieve full datasets from DAOs
    allOrdersCache = OrderDAO.getAllOrders()
    allOrderItemsCache = OrderDAO.getAllOrderItems()

    // 2. Configure the Year Selector (triggers the initial chart rendering)
    setupYearSelector()

    // 3. Load static inventory data (independent of selected year)
    loadLowStockData()

  /**
   * Navigates back to the Main Screen.
   */
  @FXML
  def handleBack(): Unit =
    MyApp.showMainScreen()

  // ==========================================
  // Year Selector Logic
  // ==========================================

  /**
   * Configures the Year ComboBox.
   * Extracts distinct years from the order history and populates the dropdown.
   * Ensures the current year is always available and selected by default.
   */
  private def setupYearSelector(): Unit =
    if yearComboBox != null then
      // functional mapping to extract years
      val availableYears = allOrdersCache
        .map(o => LocalDateTime.parse(o.orderDate, dbFormatter).getYear)
        .distinct
        .sorted
        .toBuffer

      val currentYear = LocalDateTime.now().getYear

      // Ensure current year exists in list
      if availableYears.isEmpty then
        availableYears += currentYear
      else if !availableYears.contains(currentYear) then
        availableYears += currentYear

      // Populate ComboBox using Java Converters
      yearComboBox.getItems.addAll(availableYears.asJava)

      // Set default value to the most recent year
      yearComboBox.setValue(availableYears.max)

      // Add listener to refresh charts upon selection change
      yearComboBox.setOnAction(_ => refreshChartsForSelectedYear())

      // Initial render
      refreshChartsForSelectedYear()

  /**
   * Refreshes all charts and summary cards based on the selected fiscal year.
   * Filters the cached data to include only relevant records.
   */
  private def refreshChartsForSelectedYear(): Unit =
    // Safe casting to handle potential nulls from JavaFX controls
    val selectedVal: java.lang.Integer = yearComboBox.getValue.asInstanceOf[java.lang.Integer]
    val selectedYear = if selectedVal != null then selectedVal.toInt else LocalDateTime.now().getYear

    // 1. Filter Orders for the specific year
    val ordersForYear = allOrdersCache.filter: o =>
      try
        LocalDateTime.parse(o.orderDate, dbFormatter).getYear == selectedYear
      catch
        case _: Exception => false

    // 2. Filter OrderItems (Data Joining)
    // First, identify all Order IDs that belong to the selected year
    val orderIdsForYear = ordersForYear.map(_.id).toSet
    // Then, retain only items associated with those Order IDs
    val itemsForYear = allOrderItemsCache.filter(item => orderIdsForYear.contains(item.orderId))

    // 3. Update specific UI sections
    updateSummaryCards(ordersForYear, selectedYear)
    updateMonthlyGraph(ordersForYear, selectedYear)
    updateTopSellingList(itemsForYear)

  // ==========================================
  // Data Aggregation Logic
  // ==========================================

  /**
   * Calculates and updates the total sales figures for Day, Month, and Year.
   *
   * @param orders The list of orders filtered for the selected year.
   * @param year The year currently being viewed.
   */
  private def updateSummaryCards(orders: List[Order], year: Int): Unit =
    val now = LocalDateTime.now()
    val isCurrentYear = (year == now.getYear)

    // Pre-process orders into (DateTime, Amount) tuples
    val processed = orders.map: o =>
      try
        (LocalDateTime.parse(o.orderDate, dbFormatter), o.totalAmount)
      catch
        case _: Exception => (now.minusYears(100), 0.0) // Fallback for parsing errors

    // Calculate Daily Total (Only relevant if viewing current year)
    val dailyTotal = if isCurrentYear then
      processed.filter(_._1.toLocalDate.isEqual(now.toLocalDate)).map(_._2).sum
    else
      0.0

    // Calculate Monthly Total (Only relevant if viewing current year)
    val monthlyTotal = if isCurrentYear then
      processed.filter(_._1.getMonth == now.getMonth).map(_._2).sum
    else
      0.0

    // Calculate Yearly Total
    val yearlyTotal = processed.map(_._2).sum

    // Update UI Labels using FormatUtil
    if salesDayLabel != null then salesDayLabel.setText(FormatUtil.formatPrice(dailyTotal))
    if salesMonthLabel != null then salesMonthLabel.setText(FormatUtil.formatPrice(monthlyTotal))
    if salesYearLabel != null then salesYearLabel.setText(FormatUtil.formatPrice(yearlyTotal))

  /**
   * Updates the BarChart to show monthly sales trends.
   * Aggregates total sales by month and populates the chart series.
   */
  private def updateMonthlyGraph(orders: List[Order], year: Int): Unit =
    if yearlyChart != null then
      yearlyChart.getData.clear()
      val series = new XYChart.Series[String, Number]()
      series.setName(s"Monthly Trend ($year)")

      // Group orders by Month Enum -> Sum amounts
      val monthlyData = orders
        .groupBy(o => LocalDateTime.parse(o.orderDate, dbFormatter).getMonth)
        .map { case (month, list) => (month, list.map(_.totalAmount).sum) }

      // Iterate through all 12 months to ensure the X-Axis is complete
      for m <- Month.values() do
        val total = monthlyData.getOrElse(m, 0.0)
        // Use first 3 letters of month name (e.g., "JAN")
        series.getData.add(new XYChart.Data(m.name().take(3), total))

      yearlyChart.getData.add(series)

  /**
   * Updates the "Top Selling Products" list.
   * Dynamically calculates the most popular items based on the filtered dataset.
   *
   * @param items The list of order items sold in the selected year.
   */
  private def updateTopSellingList(items: List[OrderItem]): Unit =
    // Logic: Group by Product Name -> Sum Quantity -> Sort Descending -> Take Top 5
    val topProducts = items
      .groupBy(_.medName)
      .map { case (name, list) => (name, list.map(_.quantity).sum) }
      .toList
      .sortBy(_._2)(Ordering[Int].reverse)
      .take(5)

    if topSellingList != null then
      topSellingList.getItems.clear()

      if topProducts.isEmpty then
        topSellingList.getItems.add("No sales data for this year.")
      else
        // Render with Rank Icons (Gold, Silver, Bronze)
        topProducts.zipWithIndex.foreach: (product, idx) =>
          val (name, qty) = product
          val rank = idx + 1
          val icon = if rank == 1 then "Top 1:" else if rank == 2 then "Top 2:" else if rank == 3 then "Top 3:" else s"#$rank"
          topSellingList.getItems.add(f"$icon $name ($qty sold)")

  /**
   * Loads items with low stock levels (Stock < 10).
   * This data is static and reflects the current inventory state regardless of the selected year.
   */
  private def loadLowStockData(): Unit =
    val allMeds = MedicationDAO.getAll()
    val lowStockMeds = allMeds.filter(_.stock.value < 10)

    if lowStockList != null then
      lowStockList.getItems.clear()
      lowStockMeds.foreach: med =>
        val info = f"${med.name.value} (Stock: ${med.stock.value})"
        lowStockList.getItems.add(info)

      if lowStockList.getItems.isEmpty then
        lowStockList.getItems.add("All items are well stocked.")

end SalesReportController