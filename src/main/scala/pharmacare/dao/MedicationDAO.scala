package pharmacare.model

import scalikejdbc.*
import pharmacare.util.Database
import scala.util.Try

object MedicationDAO extends Database:


  def initializeTable(): Unit =
    DB.autoCommit { implicit session =>
      sql"""
        create table medication (
          id int not null GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
          name varchar(100),
          type varchar(50),
          price double,
          description varchar(500),
          stock int,
          image_path varchar(100)
        )
      """.execute.apply()
    }


  def getAll(): List[Medication] =
    DB.readOnly { implicit session =>
      sql"select * from medication".map { rs =>
        Medication(
          rs.string("name"),
          rs.string("type"),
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
          insert into medication (name, type, description, price, stock, image_path) 
          values (${m.name.value}, ${m.medType.value}, ${m.description.value}, ${m.price.value}, ${m.stock.value}, ${m.imagePath.value})
        """.update.apply()
      else
        sql"""
          update medication set 
            type = ${m.medType.value}, 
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