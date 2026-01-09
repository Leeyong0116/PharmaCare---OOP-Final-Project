package pharmacare.util

import pharmacare.model.{Cart, Medication}
import pharmacare.util.AlertUtil

object CartUtil:


  def handleAddToCart(med: Medication, quantity: Int)(onSuccess: => Unit): Unit =
    val currentStock = med.stock.value

    // check stock availability
    if quantity > currentStock then
      AlertUtil.showWarning(
        "Out of Stock",
        "Insufficient Quantity",
        s"Only $currentStock unit(s) left. Please choose less."
      )
    else

      (1 to quantity).foreach(_ => Cart.addItem(med))
      
      med.stock.value = currentStock - quantity
      
      AlertUtil.showInformation(
        "Success",
        "Added to Cart",
        s"$quantity x ${med.name.value} added to your cart."
      )

      onSuccess

end CartUtil