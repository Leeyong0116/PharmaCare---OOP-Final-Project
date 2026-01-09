package pharmacare.dao

import pharmacare.model.Medication
import pharmacare.util.Database
import scalikejdbc.*
import java.sql.SQLException

object MedicationDAO extends Database:

  def initializeTable(): Unit = {
    DB autoCommit { implicit session =>
      try {
        // 尝试直接创建表
        sql"""
          create table medication (
            id int generated always as identity primary key,
            name varchar(100) not null,
            brand varchar(100),
            form varchar(50),
            category varchar(100),
            symptoms varchar(200),
            description varchar(1000),
            price double,
            stock int,
            image_path varchar(200)
          )
        """.execute.apply()
        println("Table MEDICATION created successfully.")
      } catch {
        // 捕获 "Table already exists" 异常 (Derby SQLState: X0Y32)
        case e: SQLException if e.getSQLState == "X0Y32" =>
        // 表已存在，忽略错误，什么都不做
        case e: Exception =>
          e.printStackTrace()
      }
    }
  }

  def getAll(): List[Medication] =
    DB readOnly { implicit session =>
      sql"select * from medication"
        .map(Medication.fromResultSet)
        .list.apply()
    }

  def save(med: Medication): Unit =
    DB autoCommit { implicit session =>
      sql"""
        insert into medication (name, brand, form, category, symptoms, description, price, stock, image_path)
        values (
          ${med.name.value}, 
          ${med.brand.value}, 
          ${med.form.value}, 
          ${med.category.value}, 
          ${med.symptoms.value}, 
          ${med.description.value}, 
          ${med.price.value}, 
          ${med.stock.value}, 
          ${med.imagePath.value}
        )
      """.update.apply()
    }

  def update(med: Medication): Unit =
    DB autoCommit { implicit session =>
      sql"""
        update medication 
        set brand = ${med.brand.value},
            form = ${med.form.value},
            category = ${med.category.value},
            symptoms = ${med.symptoms.value},
            description = ${med.description.value},
            price = ${med.price.value},
            stock = ${med.stock.value},
            image_path = ${med.imagePath.value}
        where name = ${med.name.value}
      """.update.apply()
    }

  def delete(name: String): Unit =
    DB autoCommit { implicit session =>
      sql"delete from medication where name = $name".update.apply()
    }

end MedicationDAO