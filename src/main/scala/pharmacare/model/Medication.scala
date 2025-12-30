package sunway.model

import scalafx.beans.property.{StringProperty, DoubleProperty, IntegerProperty}

// Model 只负责定义数据结构
class Medication(val nameS: String, val typeS: String, var descriptionS: String):
  def this() = this("", "", "")

  val name = new StringProperty(nameS)
  val medType = new StringProperty(typeS)
  val description = new StringProperty(descriptionS)
  val price = DoubleProperty(0.0)
  val stock = IntegerProperty(0)

object Medication:
  // 用于从数据库记录创建对象的辅助方法
  def apply(nameS: String, typeS: String, descS: String, priceD: Double, stockI: Int): Medication =
    val m = new Medication(nameS, typeS, descS)
    m.price.value = priceD
    m.stock.value = stockI
    m