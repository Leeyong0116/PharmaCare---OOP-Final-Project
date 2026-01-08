package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.layout.VBox
import javafx.stage.FileChooser
import javafx.stage.FileChooser.ExtensionFilter
import pharmacare.MyApp
import pharmacare.dao.OrderDAO
import pharmacare.model.{Order, OrderItem}
import pharmacare.util.{FormatUtil, AlertUtil, ReceiptGenerator}
import scalafx.scene.layout.{VBox as ScalaVBox, HBox as ScalaHBox, Priority}
import scalafx.scene.control.{Label as ScalaLabel, Button as ScalaButton}
import scalafx.geometry.{Pos, Insets}
import scalafx.Includes.*
import java.awt.Desktop
import java.io.File

class OrderHistoryController:

  @FXML var historyContainer: VBox = _

  @FXML
  def initialize(): Unit =
    loadHistory()

  def loadHistory(): Unit =
    val sContainer = new ScalaVBox(historyContainer)
    sContainer.children.clear()

    val user = MyApp.currentUser.getOrElse:
      return

    val history = OrderDAO.getHistory(user.username)

    if history.isEmpty then
      val emptyLabel = new ScalaLabel("No orders found.")
      emptyLabel.styleClass.add("empty-history-label")
      sContainer.children.add(emptyLabel)
    else
      for (order, items) <- history do
        sContainer.children.add(createOrderCard(order, items))

  def createOrderCard(order: Order, items: List[OrderItem]): ScalaVBox =
    new ScalaVBox:
      styleClass.add("order-card")
      spacing = 10

      children = List(
        // === 1. Header ===
        new ScalaHBox:
          alignment = Pos.CenterLeft
          spacing = 15
          children = List(
            new ScalaLabel(s"Date: ${order.orderDate}"):
              styleClass.add("order-date")
            ,
            new ScalaLabel(order.status):
              styleClass.add("order-status")
            ,
            new ScalaLabel(s"(${order.paymentMethod})"):
              style = "-fx-text-fill: #888; -fx-font-size: 12px; -fx-padding: 2 0 0 5;"
            ,
            new ScalaHBox:
              hgrow = Priority.Always
              alignment = Pos.CenterRight
              children = new ScalaLabel(s"Total: ${FormatUtil.formatPrice(order.totalAmount)}"):
                styleClass.add("order-total")
          )
        ,

        new ScalaLabel("------------------------------------------------------"):
          styleClass.add("separator-line")
        ,

        // === 2. Items List (The error was here) ===
        new ScalaVBox:
          spacing = 8
          children = items.map { item =>
            new ScalaHBox:
              spacing = 10
              children = List(
                new ScalaLabel(s"• ${item.medName}"):
                  prefWidth = 250
                  styleClass.add("item-text")
                ,
                new ScalaLabel(s"x${item.quantity}"):
                  styleClass.add("item-text")
                ,
                // This part was cut off in your code
                new ScalaHBox:
                  hgrow = Priority.Always
                  alignment = Pos.CenterRight
                  children = new ScalaLabel(FormatUtil.formatPrice(item.price)):
                    styleClass.add("item-price")
              )
          }
        ,

        new ScalaLabel("------------------------------------------------------"):
          styleClass.add("separator-line")
        ,

        // === 3. Footer / Download Button ===
        new ScalaHBox:
          alignment = Pos.CenterRight
          children = new ScalaButton("Download Receipt"):
            styleClass.add("white-button")
            style = "-fx-font-size: 12px; -fx-padding: 5 15;"
            onAction = _ => handleDownloadReceipt(order, items)
      )

  def handleDownloadReceipt(order: Order, items: List[OrderItem]): Unit =
    val user = MyApp.currentUser.getOrElse:
      return

    val fileChooser = new FileChooser()
    fileChooser.setTitle(s"Save Receipt #${order.id}")
    fileChooser.setInitialFileName(s"Receipt_${order.id}.pdf")
    fileChooser.getExtensionFilters.add(new ExtensionFilter("PDF Files", "*.pdf"))

    val selectedFile = fileChooser.showSaveDialog(MyApp.stage)

    if selectedFile != null then
      ReceiptGenerator.saveHistoryTo(selectedFile, order, items, user)

      val confirmed = AlertUtil.showConfirmation("Success", "Receipt Downloaded", s"Open ${selectedFile.getName} now?")

      if confirmed then
        try
          if Desktop.isDesktopSupported then Desktop.getDesktop.open(selectedFile)
        catch
          case e: Exception => e.printStackTrace()

  @FXML
  def handleBack(): Unit =
    MyApp.showMainScreen()

end OrderHistoryController