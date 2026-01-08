package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.Label
import javafx.stage.Stage
import pharmacare.model.{Cart, User}
import pharmacare.dao.OrderDAO
import pharmacare.util.{AlertUtil, FormatUtil}
import pharmacare.MyApp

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

  // === 1. Card Payment ===
  @FXML
  def handleCard(): Unit = {
    // 模拟信用卡处理延迟
    processPayment("Credit/Debit Card")
  }

  // === 2. TnG Payment ===
  @FXML
  def handleTnG(): Unit = {
    // 模拟电子钱包
    processPayment("Touch 'n Go")
  }

  // === 3. COD Payment ===
  @FXML
  def handleCOD(): Unit = {
    processPayment("Cash on Delivery")
  }
  
    // process payment logic
  def processPayment(method: String): Unit = {
 
    val success = OrderDAO.createOrder(currentUser.username, Cart.items.toList, totalAmount, method)

    if (success) {
      dialogStage.close()

      Cart.clear() 

      if (AlertUtil.showConfirmation("Payment Successful", s"Paid via $method", "Order placed! View History?")) {
        MyApp.showOrderHistoryScreen()
      } else {
        MyApp.showMainScreen()
      }
    } else {
      AlertUtil.showError("Error", "Payment Failed", "Something went wrong. Please try again.")
    }
  }

  @FXML
  def handleCancel(): Unit = {
    dialogStage.close()
  }

end PaymentController