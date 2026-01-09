package pharmacare.model

import scalafx.beans.property.{StringProperty, DoubleProperty, IntegerProperty}
import scalikejdbc.*
import pharmacare.util.Database

class Medication(nameS: String, brandS: String, formS: String, categoryS: String, symptomsS: String, descriptionS: String, priceD: Double, stockI: Int, imagePathS: String):

  var name = StringProperty(nameS)
  var brand = StringProperty(brandS)
  var form = StringProperty(formS)
  var category = StringProperty(categoryS)
  var symptoms = StringProperty(symptomsS)
  var description = StringProperty(descriptionS)
  var price = DoubleProperty(priceD)
  var stock = IntegerProperty(stockI)
  var imagePath = StringProperty(imagePathS)

  def medType: StringProperty = category

end Medication

object Medication extends Database:

  def fromResultSet(rs: WrappedResultSet): Medication =
    new Medication(
      rs.string("name"),
      rs.string("brand"),
      rs.string("form"),
      rs.string("category"),
      rs.string("symptoms"),
      rs.string("description"),
      rs.double("price"),
      rs.int("stock"),
      rs.string("image_path")
    )

end Medication