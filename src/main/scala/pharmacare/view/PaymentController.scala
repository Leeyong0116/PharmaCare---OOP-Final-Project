package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.Label
import javafx.stage.{Stage, FileChooser}
import javafx.stage.FileChooser.ExtensionFilter
import pharmacare.model.{Cart, User}
import pharmacare.dao.OrderDAO
import pharmacare.util.{AlertUtil, FormatUtil, ReceiptGenerator}
import pharmacare.MyApp
import java.awt.Desktop
import java.io.File

class PaymentController:

  @FXML var amountLabel: Label = _

  var dialogStage: Stage = _
  var currentUser: User = _
  var totalAmount: Double = 0.0

  def setPaymentDetails(stage: Stage, user: User, total: Double): Unit = {
    this.dialogStage = stage
    this.currentUser = user
    this.totalAmount = total
    amountLabel.setText(s"Total: ${FormatUtil.formatPrice(total)}")
  }

  @FXML def handleCard(): Unit = processPayment("Credit/Debit Card")
  @FXML def handleTnG(): Unit = processPayment("Touch 'n Go")
  @FXML def handleCOD(): Unit = processPayment("Cash on Delivery")

  // core logic
  def processPayment(method: String): Unit = {
    //  save order to database
    val orderId = OrderDAO.createOrder(currentUser.username, Cart.items.toList, totalAmount, method)

    if (orderId != -1) {


      val fileChooser = new FileChooser()
      fileChooser.setTitle("Save Receipt")
      fileChooser.setInitialFileName(s"Receipt_$orderId.pdf")
      fileChooser.getExtensionFilters.add(new ExtensionFilter("PDF Files", "*.pdf"))


      val selectedFile = fileChooser.showSaveDialog(dialogStage)

      if (selectedFile != null) {

        ReceiptGenerator.saveTo(selectedFile, orderId, currentUser, Cart.items.toList, totalAmount, method)


        if (AlertUtil.showConfirmation("Success", "Receipt Saved", s"File saved to:\n${selectedFile.getAbsolutePath}\n\nOpen it now?")) {
          try {
            if (Desktop.isDesktopSupported) Desktop.getDesktop.open(selectedFile)
          } catch {
            case e: Exception => e.printStackTrace()
          }
        }
      } else {

        AlertUtil.showInformation("Payment Successful", "Order Placed", "You can view this order in your History.")
      }


      dialogStage.close()
      Cart.clear()
      MyApp.showOrderHistoryScreen()

    } else {
      AlertUtil.showError("Error", "Payment Failed", "Database error occurred.")
    }
  }

  @FXML
  def handleCancel(): Unit = {
    dialogStage.close()
  }

end PaymentController