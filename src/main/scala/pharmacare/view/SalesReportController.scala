package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, ListView}
import javafx.scene.chart.{BarChart, XYChart}
import pharmacare.MyApp
import pharmacare.dao.{OrderDAO, MedicationDAO}
import pharmacare.util.FormatUtil
import java.time.format.DateTimeFormatter
import java.time.LocalDateTime
import java.time.Month
import scala.jdk.CollectionConverters.*

class SalesReportController:


  @FXML var salesDayLabel: Label = _
  @FXML var salesMonthLabel: Label = _
  @FXML var salesYearLabel: Label = _

  // Row 1 Graphs
  @FXML var salesChart: BarChart[String, Number] = _  // Past 7 Days
  @FXML var yearlyChart: BarChart[String, Number] = _ // Past Year [NEW]

  // Row 2 Lists
  @FXML var lowStockList: ListView[String] = _
  @FXML var topSellingList: ListView[String] = _

  private val dbFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

  @FXML
  def initialize(): Unit =
    loadSalesSummaryAndDailyGraph()
    loadYearlyTrendData() // [NEW] 加载年度趋势图
    loadLowStockData()
    loadTopSellingData()

  @FXML
  def handleBack(): Unit =
    MyApp.showMainScreen()


  // top sales list
  private def loadTopSellingData(): Unit =
    val allItems = OrderDAO.getAllOrderItems()

    // Group -> Sum -> Sort -> Take 5
    val topProducts = allItems
      .groupBy(_.medName)
      .map { case (name, items) => (name, items.map(_.quantity).sum) }
      .toList
      .sortBy(_._2)(Ordering[Int].reverse)
      .take(5)

    if topSellingList != null then
      topSellingList.getItems.clear()
      if topProducts.isEmpty then
        topSellingList.getItems.add("No sales data available yet.")
      else
        topProducts.zipWithIndex.foreach { case ((name, totalQty), index) =>
          val rank = index + 1

          topSellingList.getItems.add(f"$name - Sold: $totalQty units")
        }



  private def loadYearlyTrendData(): Unit =
    val allOrders = OrderDAO.getAllOrders()
    val now = LocalDateTime.now()


    val pastYearOrders = allOrders.filter { order =>
      try
        val date = LocalDateTime.parse(order.orderDate, dbFormatter)
        date.isAfter(now.minusMonths(12))
      catch
        case _: Exception => false
    }


    val monthlySales = pastYearOrders.groupBy { order =>
      LocalDateTime.parse(order.orderDate, dbFormatter).getMonth
    }.map { case (month, orders) =>
      (month, orders.map(_.totalAmount).sum)
    }


    val series = new XYChart.Series[String, Number]()
    series.setName("Monthly Sales")


    for i <- 11 to 0 by -1 do
      val targetMonth = now.minusMonths(i).getMonth
      val total = monthlySales.getOrElse(targetMonth, 0.0)

      series.getData.add(new XYChart.Data(targetMonth.name().take(3), total))

    if yearlyChart != null then
      yearlyChart.getData.clear()
      yearlyChart.getData.add(series)


  // chart sales summary
  private def loadSalesSummaryAndDailyGraph(): Unit =
    val allOrders = OrderDAO.getAllOrders()
    val now = LocalDateTime.now()


    val processedOrders = allOrders.map { order =>
      try
        val date = LocalDateTime.parse(order.orderDate, dbFormatter)
        (date, order.totalAmount)
      catch
        case _: Exception => (now.minusYears(100), 0.0)
    }

    
    val dailyTotal = processedOrders.filter(o => o._1.toLocalDate.isEqual(now.toLocalDate)).map(_._2).sum
    val monthlyTotal = processedOrders.filter(o => o._1.getMonth == now.getMonth && o._1.getYear == now.getYear).map(_._2).sum
    val yearlyTotal = processedOrders.filter(o => o._1.getYear == now.getYear).map(_._2).sum

    if salesDayLabel != null then salesDayLabel.setText(FormatUtil.formatPrice(dailyTotal))
    if salesMonthLabel != null then salesMonthLabel.setText(FormatUtil.formatPrice(monthlyTotal))
    if salesYearLabel != null then salesYearLabel.setText(FormatUtil.formatPrice(yearlyTotal))


    val last7Days = (0 to 6).map(i => now.minusDays(i).toLocalDate).reverse
    val chartSeries = new XYChart.Series[String, Number]()
    chartSeries.setName("Daily Sales")

    last7Days.foreach { date =>
      val sumForDay = processedOrders
        .filter(o => o._1.toLocalDate.isEqual(date))
        .map(_._2)
        .sum
      chartSeries.getData.add(new XYChart.Data[String, Number](date.toString, sumForDay))
    }

    if salesChart != null then
      salesChart.getData.clear()
      salesChart.getData.add(chartSeries)


  // LOW STOCK
  private def loadLowStockData(): Unit =
    val allMeds = MedicationDAO.getAll()
    val lowStockMeds = allMeds.filter(_.stock.value < 10)

    if lowStockList != null then
      lowStockList.getItems.clear()
      lowStockMeds.foreach { med =>
        lowStockList.getItems.add(f"${med.name.value} (Stock: ${med.stock.value})")
      }
      if lowStockList.getItems.isEmpty then
        lowStockList.getItems.add(" All items are well stocked.")

end SalesReportController