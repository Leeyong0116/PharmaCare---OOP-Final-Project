package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, TableColumn, TableView}
import pharmacare.model.{Cart, Medication}
import pharmacare.MyApp
import scalafx.Includes.*
import javafx.event.ActionEvent
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.{ReadOnlyObjectWrapper, ReadOnlyStringWrapper}

class CartController:

  case class CartItem(medication: Medication , quantity: Int)

  @FXML var cartTable: TableView[CartItem] = _
  @FXML var nameColumn: TableColumn[CartItem, String] = _
  @FXML var priceColumn: TableColumn[CartItem, Double] = _
  @FXML var quantityColumn: TableColumn[CartItem, Int] = _ // ✅ 新增的数量列
  @FXML var totalLabel: Label = _

  @FXML
  def initialize(): Unit = {
    loadCartData()
  }

  def loadCartData(): Unit = {
    val allMeds =Cart.items
    // Group by name
    val groupedMap = allMeds.groupBy(_.name.value)

    val displayList = groupedMap.map { case(_, medList) =>
      CartItem(medList.head, medList.size)
    }.toSeq

    cartTable.setItems(ObservableBuffer.from(displayList))

    nameColumn.cellValueFactory = cellData => cellData.value.medication.name
    priceColumn.cellValueFactory = cellData => ReadOnlyObjectWrapper(cellData.value.medication.price.value)

    quantityColumn.cellValueFactory = cellData => ReadOnlyObjectWrapper(cellData.value.quantity)

    updateTotal()
  }

  def updateTotal(): Unit = {
    val total = Cart.getTotalPrice
    totalLabel.setText(f"Total: RM $total%.2f")
  }

  @FXML
  def handleBack(): Unit = {
    MyApp.showMainScreen()
  }

  @FXML
  def handleCheckout(event: ActionEvent): Unit = {
    if (Cart.items.isEmpty) {
      new Alert(AlertType.Warning) {
        initOwner(MyApp.stage)
        title = "Empty Cart"
        headerText = "No Items"
        contentText = "Please add items before checking out."
      }.showAndWait()
    } else {
      val total = Cart.getTotalPrice

      new Alert(AlertType.Information) {
        initOwner(MyApp.stage)
        title = "Checkout"
        headerText = "Payment Successful!"
        contentText = f"You have paid RM $total%.2f.\nThank you for shopping!"
      }.showAndWait()

      Cart.clear()
      loadCartData()
      updateTotal()
    }
  }

end CartController

