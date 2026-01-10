package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.layout.VBox
import javafx.stage.FileChooser
import javafx.stage.FileChooser.ExtensionFilter
import pharmacare.MyApp
import pharmacare.dao.OrderDAO
import pharmacare.model.{Order, OrderItem}
import pharmacare.util.{AlertUtil, ReceiptGenerator}
import pharmacare.view.components.OrderCard 
import scalafx.scene.layout.{VBox as ScalaVBox}
import scalafx.scene.control.{Label as ScalaLabel}
import scalafx.Includes.*
import java.awt.Desktop
import java.io.File

/**
 * Controller class for the Order History Screen.
 * Responsible for fetching past orders and using OrderCard components to display them.
 */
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

    val history = OrderDAO.getHistory(user.username.value)

    if history.isEmpty then
      val emptyLabel = new ScalaLabel("No orders found.")
      emptyLabel.styleClass.add("empty-history-label")
      sContainer.children.add(emptyLabel)
    else
      // Iterate through history and create OrderCard components
      for (order, items) <- history do
        // [MODIFIED] Use the new OrderCard class
        // We pass 'handleDownloadReceipt' as a callback function
        val card = new OrderCard(order, items, handleDownloadReceipt)
        sContainer.children.add(card)

  // [REMOVED] createOrderCard method is gone! The code is much cleaner.

  /**
   * Handles the file chooser and PDF generation logic.
   * This is passed to the OrderCard as a callback.
   */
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