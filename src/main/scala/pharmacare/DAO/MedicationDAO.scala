package sunway.model

import scalikejdbc.*
import sunway.util.Database
import scala.util.Try

object MedicationDAO extends Database:

  // 初始化表格
  def initializeTable(): Unit =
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

  // 获取所有数据
  def getAll(): List[Medication] =
    DB.readOnly { implicit session =>
      sql"select * from medication".map { rs =>
        Medication(
          rs.string("name"),
          rs.string("type"),
          rs.string("description"),
          rs.double("price"),
          rs.int("stock")
        )
      }.list.apply()
    }

  // 保存或更新
  def save(m: Medication): Try[Int] =
    val exists = DB.readOnly { implicit session =>
      sql"select count(*) from medication where name = ${m.name.value}"
        .map(rs => rs.int(1)).single.apply().getOrElse(0) > 0
    }

    Try(DB.autoCommit { implicit session =>
      if !exists then
        sql"""
          insert into medication (name, type, description, price, stock)
          values (${m.name.value}, ${m.medType.value}, ${m.description.value}, ${m.price.value}, ${m.stock.value})
        """.update.apply()
      else
        sql"""
          update medication set
            type = ${m.medType.value},
            description = ${m.description.value},
            price = ${m.price.value},
            stock = ${m.stock.value}
          where name = ${m.name.value}
        """.update.apply()
    })

  // 删除
  def delete(name: String): Try[Int] =
    Try(DB.autoCommit { implicit session =>
      sql"delete from medication where name = $name".update.apply()
    })