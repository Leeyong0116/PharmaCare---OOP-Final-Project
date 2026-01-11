package pharmacare.util

import pharmacare.model.{Cart, Medication}
import pharmacare.util.AlertUtil
import pharmacare.dao.CartItemDAO
import pharmacare.MyApp

/**
 * Utility object designed to manage shopping cart operations.
 * Encapsulates logic for stock validation, real-time UI updates, and
 * persistent storage synchronization via the Data Access Layer.
 */
object CartUtil:

  /**
   * Facilitates the addition of medication items to the user's shopping cart.
   * Performs stock validation, persists the item to the database for session continuity,
   * and updates the in-memory application state.
   *
   * @param med The specific medication entity to be added.
   * @param quantity The number of units requested by the user.
   * @param onSuccess A call-by-name parameter representing a callback procedure.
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
      // ---------------------------------------------------------
      // Database Persistence Synchronization
      // ---------------------------------------------------------
      // Persist the selected item to the 'cart_item' table immediately.
      // This ensures the user's shopping progress is saved across sessions.
      if MyApp.currentUser.isDefined then
        val username = MyApp.currentUser.get.username.value
        CartItemDAO.upsert(username, med.name.value, quantity)

      // ---------------------------------------------------------
      // In-Memory State Update
      // ---------------------------------------------------------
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