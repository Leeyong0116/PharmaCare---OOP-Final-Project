package pharmacare.view

import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.control.{Label, TableColumn, TableView}
import javafx.scene.{Parent, Scene}
import javafx.stage.{Modality, Stage}
import pharmacare.model.{Cart, CartItem}
import pharmacare.MyApp
import scalafx.Includes.*
import scalafx.beans.property.ReadOnlyObjectWrapper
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


    try {
      val loader = new FXMLLoader(getClass.getResource("PaymentDialog.fxml"))

      val page = loader.load[Parent]()

      val dialogStage = new Stage()
      dialogStage.setTitle("Select Payment Method")
      dialogStage.initModality(Modality.WINDOW_MODAL)
      dialogStage.initOwner(MyApp.stage)
      dialogStage.setScene(new Scene(page))


      val controller = loader.getController[PaymentController]()
      controller.setPaymentDetails(dialogStage, currentUser, total)

      dialogStage.showAndWait()

      refreshTable()
      updateTotal()

    } catch {
      case e: Exception =>
        e.printStackTrace()
        AlertUtil.showError("Error", "Could not load payment", e.getMessage)
    }
  }

end CartController