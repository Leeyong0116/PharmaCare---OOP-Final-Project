package pharmacare.model

import scalafx.beans.property.ObjectProperty
import scalafx.collections.ObservableBuffer


class CartItem(val medication: Medication, val quantity: ObjectProperty[Int]) {
  
  def total: Double = medication.price.value * quantity.value
}


object Cart {
  
  val items = new ObservableBuffer[CartItem]()
  
  def addItem(med: Medication): Unit = {
    items.find(_.medication.name.value == med.name.value) match {
      case Some(existingItem) =>
        existingItem.quantity.value += 1
        
      case None =>
        items += new CartItem(med, ObjectProperty(1))
    }
  }
  
  def remove(item: CartItem): Unit = {
    items -= item
  }
  
  def clear(): Unit = {
    items.clear()
  }
}