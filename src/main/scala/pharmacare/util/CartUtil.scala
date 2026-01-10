package pharmacare.util

import pharmacare.model.{Cart, Medication}
import pharmacare.util.AlertUtil

/**
 * Utility object designed to manage shopping cart operations.
 * It encapsulates the logic for adding items to the cart, including stock validation
 * and user feedback mechanisms.
 */
object CartUtil:

  /**
   * Facilitates the addition of medication items to the user's shopping cart.
   * This method performs a pre-validation check against available stock levels
   * before committing the transaction. Upon successful addition, it updates the
   * local inventory model and triggers a callback function.
   *
   * @param med The specific medication entity to be added.
   * @param quantity The number of units requested by the user.
   * @param onSuccess A call-by-name parameter representing a callback procedure
   * to be executed immediately after a successful operation.
   */
  def handleAddToCart(med: Medication, quantity: Int)(onSuccess: => Unit): Unit =
    val currentStock = med.stock.value

    // Validation: Verify if the requested quantity exceeds available inventory
    if quantity > currentStock then
      AlertUtil.showWarning(
        "Out of Stock",
        "Insufficient Quantity",
        s"Only $currentStock unit(s) left. Please choose less."
      )
    else
      // Transaction: Iteratively add the specified number of items to the global Cart state
      (1 to quantity).foreach(_ => Cart.addItem(med))

      // Update Model: Decrement the local stock value to reflect the reservation
      med.stock.value = currentStock - quantity

      // User Feedback: Notify the user of the successful action
      AlertUtil.showInformation(
        "Success",
        "Added to Cart",
        s"$quantity x ${med.name.value} added to your cart."
      )

      // Execution: Trigger the post-operation callback (e.g., to refresh the UI)
      onSuccess

end CartUtil