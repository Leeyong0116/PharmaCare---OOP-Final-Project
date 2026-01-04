package pharmacare.dao

import pharmacare.model.User
import pharmacare.util.Database
import scalikejdbc.*

object UserDAO extends Database {

  def initializeTable(): Unit = {
    DB autoCommit { implicit session =>
      if (DB.getTable("APP_USER").isEmpty) {

        sql"""
          create table app_user (
            username varchar(64) not null primary key,
            password varchar(64) not null,
            role varchar(20) not null,
            address varchar(255),
            state varchar(50),
            age int,
            gender varchar(20)
          )
        """.execute.apply()
      }
    }
  }

  def find(username: String): Option[User] = {
    DB readOnly { implicit session =>
      sql"select * from app_user where username = ${username}"
        .map(rs => User(
          rs.string("username"),
          rs.string("password"),
          rs.string("role"),
          rs.stringOpt("address").getOrElse(""),
          rs.stringOpt("state").getOrElse("Selangor"), // ✅ 读取 state
          rs.intOpt("age").getOrElse(0),
          rs.stringOpt("gender").getOrElse("N/A")
        ))
        .single.apply()
    }
  }

  def save(user: User): Unit = {
    DB autoCommit { implicit session =>
      sql"""
        insert into app_user (username, password, role, address, state, age, gender)
        values (${user.username}, ${user.password}, ${user.role}, ${user.address}, ${user.state}, ${user.age}, ${user.gender})
      """.update.apply()
    }
  }


  def update(user: User): Unit = {
    DB autoCommit { implicit session =>
      sql"""
        update app_user
        set password = ${user.password},
            address = ${user.address},
            state = ${user.state},
            age = ${user.age},
            gender = ${user.gender}
        where username = ${user.username}
      """.update.apply()
    }
  }

  def updatePassword(username: String, newPass: String): Unit = {
    DB autoCommit { implicit session =>
      sql"update app_user set password = ${newPass} where username = ${username}"
        .update.apply()
    }
  }
}