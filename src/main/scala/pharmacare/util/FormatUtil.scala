package pharmacare.util

object FormatUtil {

  def formatPrice(price: Double): String = {
    f"RM $price%.2f"
  }

}