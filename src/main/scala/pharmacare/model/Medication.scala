package pharmacare.model

import scalafx.beans.property.{StringProperty, DoubleProperty, IntegerProperty}


class Medication(val nameS: String, val typeS: String, var descriptionS: String, var imagePathS: String):
  def this() = this("", "", "", "default.png")

  val name = new StringProperty(nameS)
  val medType = new StringProperty(typeS)
  val description = new StringProperty(descriptionS)
  val imagePath = new StringProperty(imagePathS)
  val price = DoubleProperty(0.0)
  val stock = IntegerProperty(0)

object Medication:

  def apply(nameS: String, typeS: String, descS: String, priceD: Double, stockI: Int, imagePathS: String): Medication =
    val m = new Medication(nameS, typeS, descS, imagePathS)
    m.price.value = priceD
    m.stock.value = stockI
    m