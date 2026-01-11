package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.Label
import javafx.stage.{Stage, FileChooser}
import javafx.stage.FileChooser.ExtensionFilter
import pharmacare.model.{Cart, User}
import pharmacare.dao.{OrderDAO, CartItemDAO}
import pharmacare.util.{AlertUtil, FormatUtil, ReceiptGenerator}
import pharmacare.MyApp
import scalafx.Includes.*
import java.awt.Desktop
import java.io.File

/**
 * Controller class for the Payment Selection Dialog.
 * Handles the final step of the checkout process, including payment method selection,
 * order creation in the database, and receipt generation.
 */
class PaymentController:

  // UI Component linked via FXML
  @FXML var amountLabel: Label = _

  // State variables passed from the CartController
  var dialogStage: Stage = _
  var currentUser: User = _
  var totalAmount: Double = 0.0

  /**
   * Initializes the controller with necessary transaction details.
   * This method acts as a dependency injector, receiving data from the parent controller.
   *
   * @param stage The modal stage of this dialog.
   * @param user The currently logged-in user making the purchase.
   * @param total The calculated total amount to be paid.
   */
  def setPaymentDetails(stage: Stage, user: User, total: Double): Unit =
    this.dialogStage = stage
    this.currentUser = user
    this.totalAmount = total
    amountLabel.setText(s"Total: ${FormatUtil.formatPrice(total)}")

  // === Event Handlers for Payment Methods ===

  @FXML def handleCard(): Unit = processPayment("Credit/Debit Card")
  @FXML def handleTnG(): Unit = processPayment("Touch 'n Go")
  @FXML def handleCOD(): Unit = processPayment("Cash on Delivery")

  /**
   * Orchestrates the core payment processing logic.
   * 1. Persists the new order record in the database.
   * 2. Generates and prompts the user to save a PDF receipt.
   * 3. Purges the shopping cart from both the database (persistence layer) and memory
   * to prevent duplicate purchases.
   * 4. Redirects the user to the Order History screen.
   *
   * @param method The selected payment method string.
   */
  def processPayment(method: String): Unit =
    // Attempt to persist the order in the database
    val orderId = OrderDAO.createOrder(currentUser.username.value, Cart.items.toList, totalAmount, method)

    if orderId != -1 then
      // Configure FileChooser for receipt saving
      val fileChooser = new FileChooser()
      fileChooser.setTitle("Save Receipt")
      fileChooser.setInitialFileName(s"Receipt_$orderId.pdf")
      fileChooser.getExtensionFilters.add(new ExtensionFilter("PDF Files", "*.pdf"))

      val selectedFile = fileChooser.showSaveDialog(dialogStage)

      if selectedFile != null then
        // Generate PDF Receipt
        ReceiptGenerator.saveTo(selectedFile, orderId, currentUser, Cart.items.toList, totalAmount, method)

        // Confirm success and offer to open the file
        if AlertUtil.showConfirmation("Success", "Receipt Saved", s"File saved to:\n${selectedFile.getAbsolutePath}\n\nOpen it now?") then
          try
            if Desktop.isDesktopSupported then Desktop.getDesktop.open(selectedFile)
          catch
            case e: Exception => e.printStackTrace()
      else
        // User cancelled saving, but order is still valid
        AlertUtil.showInformation("Payment Successful", "Order Placed", "You can view this order in your History.")

      // Finalize transaction: Clear DB persistence, clear UI, close dialog, and redirect
      CartItemDAO.clearCart(currentUser.username.value)
      Cart.clear()
      dialogStage.close()
      MyApp.showOrderHistoryScreen()

    else
      AlertUtil.showError("Error", "Payment Failed", "Database error occurred.")

  /**
   * Closes the dialog without processing the payment.
   */
  @FXML
  def handleCancel(): Unit =
    dialogStage.close()

end PaymentController