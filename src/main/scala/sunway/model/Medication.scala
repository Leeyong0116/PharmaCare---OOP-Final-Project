package sunway.model

import scalafx.beans.property.{StringProperty, DoubleProperty, IntegerProperty}
import sunway.util.Database
import scalikejdbc._
import scala.util.{Try, Success, Failure}


class Medication(val nameS: String, val typeS: String, var descriptionS: String) extends Database {


  def this() = this(null, null, null)


  var name  = new StringProperty(nameS)
  var medType = new StringProperty(typeS)
  var description = new StringProperty(descriptionS)
  var price = DoubleProperty(0.0)
  var stock = IntegerProperty(0)



  def save(): Try[Int] = {
    if (!isExist) {
      Try(DB.autoCommit { implicit session =>
        sql"""
          insert into medication (name, type, description, price, stock) values
          (${name.value}, ${medType.value}, ${description.value}, ${price.value}, ${stock.value})
        """.update.apply() 
      })
    } else {
      Try(DB.autoCommit { implicit session =>
        sql"""
          update medication set
          type = ${medType.value},
          price = ${price.value},
          description = ${description.value},
          stock = ${stock.value}
          where name = ${name.value}
        """.update.apply()
      })
    }
  }


  def delete(): Try[Int] = {
    if (isExist) {
      Try(DB.autoCommit { implicit session =>
        sql"""
          delete from medication where name = ${name.value}
        """.update.apply()
      })
    } else {
      throw new Exception("Medication not found")
    }
  }


  def isExist: Boolean = {
    DB.readOnly { implicit session =>
      sql"""
        select * from medication where name = ${name.value}
      """.map(rs => rs.string("name")).single.apply()
    } match {
      case Some(x) => true
      case None => false
    }
  }
}


object Medication extends Database {


  def apply(nameS: String, typeS: String,descS: String, priceD: Double, stockI: Int): Medication = {
    new Medication(nameS, typeS,descS ) {
      price.value = priceD
      stock.value = stockI
    }
  }


  def initializeTable() = {
    DB.autoCommit { implicit session =>
      sql"""
        create table medication (
          id int not null GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
          name varchar(100),
          type varchar(50),
          price double,
          description varchar(500),
          stock int
        )
      """.execute.apply()
    }
  }


  def getAllMedications: List[Medication] = {
    DB.readOnly { implicit session =>
      sql"select * from medication".map(rs => Medication(
        rs.string("name"),
        rs.string("type"),
        rs.string("description"),
        rs.double("price"),
        rs.int("stock")
      )).list.apply()
    }
  }
}