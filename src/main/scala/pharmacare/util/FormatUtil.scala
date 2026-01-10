package pharmacare.util

/**
 * Utility object for standardizing string formatting across the application.
 * Primarily used to ensure consistent currency display (Malaysian Ringgit)
 * in all UI components.
 */
object FormatUtil:

  /**
   * Formats a raw double value into a standardized currency string.
   *
   * @param price The numerical price value.
   * @return A string formatted as "RM <price>" with two decimal precision (e.g., "RM 12.50").
   */
  def formatPrice(price: Double): String =
    f"RM $price%.2f"

end FormatUtil