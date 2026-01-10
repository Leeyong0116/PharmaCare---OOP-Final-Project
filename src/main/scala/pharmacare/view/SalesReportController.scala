package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, ListView, ComboBox}
import javafx.scene.chart.{BarChart, XYChart, CategoryAxis, NumberAxis}
import pharmacare.MyApp
import pharmacare.dao.{OrderDAO, MedicationDAO}
import pharmacare.model.{Order, OrderItem} // [Update] Import OrderItem
import pharmacare.util.FormatUtil
import java.time.format.DateTimeFormatter
import java.time.LocalDateTime
import java.time.Month
import scala.jdk.CollectionConverters.*

class SalesReportController:

  // === FXML Components ===
  @FXML var salesDayLabel: Label = _
  @FXML var salesMonthLabel: Label = _
  @FXML var salesYearLabel: Label = _
  @FXML var yearComboBox: ComboBox[Int] = _

  // Graphs
  @FXML var yearlyChart: BarChart[String, Number] = _

  // Lists
  @FXML var lowStockList: ListView[String] = _
  @FXML var topSellingList: ListView[String] = _

  private val dbFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

  // [Cache] Store data in memory to avoid DB spam
  private var allOrdersCache: List[Order] = List()
  private var allOrderItemsCache: List[OrderItem] = List() // [NEW] Cache for items

  @FXML
  def initialize(): Unit =
    // 1. Load ALL data once
    allOrdersCache = OrderDAO.getAllOrders()
    allOrderItemsCache = OrderDAO.getAllOrderItems() // [NEW] Load items

    // 2. Setup Selector (Triggers the first refresh)
    setupYearSelector()

    // 3. Load Static Data (Stock is always current status)
    loadLowStockData()

  @FXML
  def handleBack(): Unit =
    MyApp.showMainScreen()

  // ==========================================
  // Year Selector Logic
  // ==========================================
  private def setupYearSelector(): Unit =
    if yearComboBox != null then
      val availableYears = allOrdersCache
        .map(o => LocalDateTime.parse(o.orderDate, dbFormatter).getYear)
        .distinct
        .sorted
        .toBuffer

      val currentYear = LocalDateTime.now().getYear
      if availableYears.isEmpty then
        availableYears += currentYear
      else if !availableYears.contains(currentYear) then
        availableYears += currentYear

      yearComboBox.getItems.addAll(availableYears.asJava)
      yearComboBox.setValue(availableYears.max) // Default to latest
      yearComboBox.setOnAction(_ => refreshChartsForSelectedYear())

      // Trigger initial view
      refreshChartsForSelectedYear()

  private def refreshChartsForSelectedYear(): Unit =
    // Safe cast for ComboBox value
    val selectedVal: java.lang.Integer = yearComboBox.getValue.asInstanceOf[java.lang.Integer]
    val selectedYear = if selectedVal != null then selectedVal.toInt else LocalDateTime.now().getYear

    // 1. Filter Orders for this year
    val ordersForYear = allOrdersCache.filter { o =>
      try
        LocalDateTime.parse(o.orderDate, dbFormatter).getYear == selectedYear
      catch
        case _: Exception => false
    }

    // 2. Filter Items for this year (Join logic)
    // Find all Order IDs belonging to the selected year
    val orderIdsForYear = ordersForYear.map(_.id).toSet
    // Filter items that match those Order IDs
    val itemsForYear = allOrderItemsCache.filter(item => orderIdsForYear.contains(item.orderId))

    // 3. Update UI Components
    updateSummaryCards(ordersForYear, selectedYear)
    updateMonthlyGraph(ordersForYear, selectedYear)
    updateTopSellingList(itemsForYear) // [NEW] Now dynamic based on year!

  // ==========================================
  // Summary Cards
  // ==========================================
  private def updateSummaryCards(orders: List[Order], year: Int): Unit =
    val now = LocalDateTime.now()
    val isCurrentYear = (year == now.getYear)

    val processed = orders.map { o =>
      try
        (LocalDateTime.parse(o.orderDate, dbFormatter), o.totalAmount)
      catch
        case _: Exception => (now.minusYears(100), 0.0)
    }

    val dailyTotal = if isCurrentYear then
      processed.filter(_._1.toLocalDate.isEqual(now.toLocalDate)).map(_._2).sum
    else
      0.0

    val monthlyTotal = if isCurrentYear then
      processed.filter(_._1.getMonth == now.getMonth).map(_._2).sum
    else
      0.0

    val yearlyTotal = processed.map(_._2).sum

    if salesDayLabel != null then salesDayLabel.setText(FormatUtil.formatPrice(dailyTotal))
    if salesMonthLabel != null then salesMonthLabel.setText(FormatUtil.formatPrice(monthlyTotal))
    if salesYearLabel != null then salesYearLabel.setText(FormatUtil.formatPrice(yearlyTotal))

  // ==========================================
  // Monthly Graph
  // ==========================================
  private def updateMonthlyGraph(orders: List[Order], year: Int): Unit =
    if yearlyChart != null then
      yearlyChart.getData.clear()
      val series = new XYChart.Series[String, Number]()
      series.setName(s"Monthly Trend ($year)")

      val monthlyData = orders
        .groupBy(o => LocalDateTime.parse(o.orderDate, dbFormatter).getMonth)
        .map { case (month, list) => (month, list.map(_.totalAmount).sum) }

      for m <- Month.values() do
        val total = monthlyData.getOrElse(m, 0.0)
        series.getData.add(new XYChart.Data(m.name().take(3), total))

      yearlyChart.getData.add(series)

  // ==========================================
  // Trending Products (Now Dynamic!)
  // ==========================================
  private def updateTopSellingList(items: List[OrderItem]): Unit =
    // Calculation: Group by Name -> Sum Quantity -> Sort -> Take 5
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
        topProducts.zipWithIndex.foreach { case ((name, qty), idx) =>
          val rank = idx + 1
          val icon = if rank == 1 then "🥇" else if rank == 2 then "🥈" else if rank == 3 then "🥉" else s"#$rank"
          topSellingList.getItems.add(f"$icon $name ($qty sold)")
        }

  // ==========================================
  // Low Stock (Static)
  // ==========================================
  private def loadLowStockData(): Unit =
    val allMeds = MedicationDAO.getAll()
    val lowStockMeds = allMeds.filter(_.stock.value < 10)

    if lowStockList != null then
      lowStockList.getItems.clear()
      lowStockMeds.foreach { med =>
        val info = f"${med.name.value} (Stock: ${med.stock.value})"
        lowStockList.getItems.add(info)
      }
      if lowStockList.getItems.isEmpty then
        lowStockList.getItems.add("All items are well stocked.")

end SalesReportController