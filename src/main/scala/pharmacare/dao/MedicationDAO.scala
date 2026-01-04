package pharmacare.dao

import scalikejdbc.*
import pharmacare.util.Database
import scala.util.Try
import pharmacare.model.Medication

object MedicationDAO extends Database:

  def initializeTable(): Unit =
    DB.autoCommit { implicit session =>

      if (DB.getTable("MEDICATION").isEmpty) {
        sql"""
          create table medication (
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
    }


  def getAll(): List[Medication] =
    DB.readOnly { implicit session =>
      sql"select * from medication".map { rs =>
        new Medication(
          rs.string("name"),
          rs.string("category"),
          rs.string("description"),
          rs.double("price"),
          rs.int("stock"),
          rs.string("image_path")
        )
      }.list.apply()
    }

  def save(m: Medication): Try[Int] =
    val exists = DB.readOnly { implicit session =>
      sql"select count(*) from medication where name = ${m.name.value}"
        .map(rs => rs.int(1)).single.apply().getOrElse(0) > 0
    }
    Try(DB.autoCommit { implicit session =>
      if !exists then
        sql"""
          insert into medication (name, category, description, price, stock, image_path)
          values (${m.name.value}, ${m.category.value}, ${m.description.value}, ${m.price.value}, ${m.stock.value}, ${m.imagePath.value})
        """.update.apply()
      else
        sql"""
          update medication set
            category = ${m.category.value},
            description = ${m.description.value},
            price = ${m.price.value},
            stock = ${m.stock.value},
            image_path = ${m.imagePath.value}
          where name = ${m.name.value}
        """.update.apply()
    })

  def delete(name: String): Try[Int] =
    Try(DB.autoCommit { implicit session =>
      sql"delete from medication where name = $name".update.apply()
    })