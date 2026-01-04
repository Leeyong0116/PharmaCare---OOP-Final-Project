package pharmacare.model

import scalafx.beans.property.{StringProperty, DoubleProperty, IntegerProperty, ObjectProperty}
import scalikejdbc.* 
import pharmacare.util.Database


class Medication(nameS: String, categoryS: String, descriptionS: String, priceD: Double, stockI: Int, imagePathS: String):

  var name = StringProperty(nameS)
  var category = StringProperty(categoryS)
  var description = StringProperty(descriptionS)
  var price = DoubleProperty(priceD)
  var stock = IntegerProperty(stockI)
  var imagePath = StringProperty(imagePathS)

  def medType: StringProperty = category

end Medication



object Medication extends Database:

  def initializeTable(): Unit =
    DB autoCommit { implicit session =>
      sql"""
        create table if not exists medication (
          id int generated always as identity primary key,
          name varchar(100) not null,
          category varchar(100),
          description varchar(500),
          price double,
          stock int,
          image_path varchar(200)
        )
      """.execute.apply()
    }

  def fromResultSet(rs: WrappedResultSet): Medication =
    new Medication(
      rs.string("name"),
      rs.string("category"),
      rs.string("description"),
      rs.double("price"),
      rs.int("stock"),
      rs.string("image_path")
    )

end Medication