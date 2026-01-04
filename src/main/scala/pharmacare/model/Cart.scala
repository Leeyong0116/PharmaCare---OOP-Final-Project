package pharmacare.model

import scalafx.collections.ObservableBuffer



abstract class ShoppingCartTemplate :

  val items = new ObservableBuffer[Medication]()
  
  def addItem(med: Medication): Unit
  def removeItem(med: Medication): Unit
  
  def getTotalPrice: Double = {
    items.map(_.price.value).sum
  }
  
  def clear(): Unit = {
    items.clear()
  }

end ShoppingCartTemplate


object Cart extends ShoppingCartTemplate :

  override def addItem(med: Medication): Unit = {
    items += med
    println(s"[Status] Add to Cart: ${med.name.value}")
  }

  override def removeItem(med: Medication): Unit = {
    items -= med
    println(s"[Status] Remove from Cart: ${med.name.value}")
  }
  
end Cart