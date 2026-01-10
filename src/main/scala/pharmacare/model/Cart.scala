package pharmacare.model

import scalafx.beans.property.ObjectProperty
import scalafx.collections.ObservableBuffer

/**
 * Represents a distinct line item within a shopping transaction.
 * This class encapsulates the relationship between a specific medication product
 * and the quantity selected by the user.
 *
 * @param medication The specific product reference.
 * @param quantity A reactive property representing the number of units.
 */
class CartItem(val medication: Medication, val quantity: ObjectProperty[Int]):

  /**
   * Computes the total cost for this specific line item.
   * Calculated as the unit price multiplied by the quantity.
   *
   * @return The subtotal value as a Double.
   */
  def total: Double = medication.price.value * quantity.value

end CartItem

/**
 * Singleton object serving as the centralized state manager for the shopping session.
 * * Implements the **Singleton Pattern** to ensure a unified, globally accessible view
 * of the shopping cart across all UI controllers. It utilizes an `ObservableBuffer`
 * to allow UI components (like the Cart TableView) to automatically react to changes.
 */
object Cart:

  // The mutable list of items currently in the cart.
  // 'ObservableBuffer' supports listeners for UI data binding.
  val items = new ObservableBuffer[CartItem]()

  /**
   * Adds a medication to the cart using an "Upsert" (Update or Insert) strategy.
   * * logic:
   * 1. Search the existing buffer for the medication.
   * 2. If found (Some), increment the quantity of the existing item.
   * 3. If not found (None), instantiate a new CartItem and append it to the buffer.
   *
   * @param med The medication object to be added.
   */
  def addItem(med: Medication): Unit =
    items.find(_.medication.name.value == med.name.value) match
      case Some(existingItem) =>
        // Update existing item quantity
        existingItem.quantity.value += 1

      case None =>
        // Insert new item
        items += new CartItem(med, ObjectProperty(1))

  /**
   * Removes a specific item record from the cart.
   *
   * @param item The CartItem object to be removed.
   */
  def remove(item: CartItem): Unit =
    items -= item

  /**
   * Resets the shopping session by removing all items from the buffer.
   * Typically called after a successful checkout transaction.
   */
  def clear(): Unit =
    items.clear()

end Cart