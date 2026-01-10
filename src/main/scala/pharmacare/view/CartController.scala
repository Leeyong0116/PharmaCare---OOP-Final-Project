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
import java.io.IOException

/**
 * Controller class for the Shopping Cart screen.
 * Handles the display of selected items, calculation of totals,
 * and navigation to the checkout/payment process.
 */
class CartController:

  // FXML UI Components linked to the view
  @FXML var cartTable: TableView[CartItem] = _
  @FXML var nameColumn: TableColumn[CartItem, String] = _
  @FXML var priceColumn: TableColumn[CartItem, Double] = _
  @FXML var quantityColumn: TableColumn[CartItem, Int] = _
  @FXML var totalLabel: Label = _

  /**
   * Initializes the controller class.
   * This method is automatically called after the FXML file has been loaded.
   */
  @FXML
  def initialize(): Unit =
    refreshTable()

  /**
   * Populates the table with current cart items and sets up column cell factories.
   * Also triggers a recalculation of the total price.
   */
  def refreshTable(): Unit =
    val cartData = Cart.items
    cartTable.setItems(cartData)

    // Bind column cells to medication properties
    nameColumn.cellValueFactory = cellData => cellData.value.medication.name

    priceColumn.cellValueFactory = cellData =>
      ReadOnlyObjectWrapper(cellData.value.medication.price.value)

    quantityColumn.cellValueFactory = cellData =>
      ReadOnlyObjectWrapper(cellData.value.quantity.value)

    updateTotal()

  /**
   * Calculates the total cost of all items currently in the cart.
   * Updates the total label with the formatted currency string.
   */
  def updateTotal(): Unit =
    // Functional approach: Map each item to its subtotal, then sum them up
    val total = Cart.items.map(item => item.medication.price.value * item.quantity.value).sum
    totalLabel.setText(f"Total: RM $total%.2f")

  /**
   * Handles the 'Back' button action.
   * Navigates the user back to the Main Screen (Product Catalog).
   */
  @FXML
  def handleBack(): Unit =
    MyApp.showMainScreen()

  /**
   * Handles the 'Checkout' button action.
   * Validates the cart content and user session before opening the Payment Dialog.
   */
  @FXML
  def handleCheckout(): Unit =
    // Validation: Ensure cart is not empty
    if Cart.items.isEmpty then
      AlertUtil.showWarning("Empty Cart", "No items", "Please add items first.")
    else
      // Validation: Ensure user is logged in
      val currentUser = MyApp.currentUser

      if currentUser.isEmpty then
        AlertUtil.showError("Error", "Not Logged In", "Please login to checkout.")
      else
        val total = Cart.items.map(i => i.medication.price.value * i.quantity.value).sum

        try
          // Load the Payment Dialog FXML
          val loader = new FXMLLoader(getClass.getResource("PaymentDialog.fxml"))
          val page = loader.load[Parent]()

          // Create and configure the dialog Stage
          val dialogStage = new Stage()
          dialogStage.setTitle("Select Payment Method")
          dialogStage.initModality(Modality.WINDOW_MODAL) // Block interaction with main window
          dialogStage.initOwner(MyApp.stage)
          dialogStage.setScene(new Scene(page))

          // Pass necessary data (user, total amount) to the PaymentController
          val controller = loader.getController[PaymentController]()
          controller.setPaymentDetails(dialogStage, currentUser.get, total)

          // Display the dialog and wait for it to close
          dialogStage.showAndWait()

          // Refresh UI to reflect changes (e.g., empty cart after successful payment)
          refreshTable()
          updateTotal()

        catch
          case e: Exception =>
            e.printStackTrace()
            AlertUtil.showError("Error", "Could not load payment dialog", e.getMessage)

end CartController