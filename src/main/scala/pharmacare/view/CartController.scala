package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, TableColumn, TableView}
import pharmacare.model.{Cart, Medication, CartItem}
import pharmacare.MyApp
import scalafx.Includes.*
import javafx.event.ActionEvent
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.{ReadOnlyObjectWrapper, ReadOnlyStringWrapper}
import pharmacare.dao.OrderDAO
import pharmacare.util.AlertUtil

class CartController:

  @FXML var cartTable: TableView[CartItem] = _
  @FXML var nameColumn: TableColumn[CartItem, String] = _
  @FXML var priceColumn: TableColumn[CartItem, Double] = _
  @FXML var quantityColumn: TableColumn[CartItem, Int] = _
  @FXML var totalLabel: Label = _

  @FXML
  def initialize(): Unit = {
    refreshTable()
  }


  def refreshTable(): Unit = {

    val cartData = Cart.items

    cartTable.setItems(cartData)

    nameColumn.cellValueFactory = cellData => cellData.value.medication.name

    priceColumn.cellValueFactory = cellData =>
      ReadOnlyObjectWrapper(cellData.value.medication.price.value)


    quantityColumn.cellValueFactory = cellData =>
      ReadOnlyObjectWrapper(cellData.value.quantity.value)

    updateTotal()
  }

  def updateTotal(): Unit = {

    val total = Cart.items.map(item => item.medication.price.value * item.quantity.value).sum
    totalLabel.setText(f"Total: RM $total%.2f")
  }

  @FXML
  def handleBack(): Unit = {
    MyApp.showMainScreen()
  }

  @FXML
  def handleCheckout(): Unit = {
    if (Cart.items.isEmpty) {
      AlertUtil.showWarning("Empty Cart", "No items", "Please add items first.")
      return
    }

    val currentUser = MyApp.currentUser.getOrElse {
      AlertUtil.showError("Error", "Not Logged In", "Please login to checkout.")
      return
    }

    val total = Cart.items.map(i => i.medication.price.value * i.quantity.value).sum

    val success = OrderDAO.createOrder(currentUser.username, Cart.items.toList, total)

    if (success) {

      Cart.clear()
      refreshTable()
      updateTotal()

      if (AlertUtil.showConfirmation("Success", "Order Placed!", "Your order has been saved. View Order History?")) {
        MyApp.showOrderHistoryScreen()
      } else {
        MyApp.showMainScreen()
      }
    } else {
      AlertUtil.showError("Error", "Transaction Failed", "Could not save order. Please try again.")
    }
  }

end CartController