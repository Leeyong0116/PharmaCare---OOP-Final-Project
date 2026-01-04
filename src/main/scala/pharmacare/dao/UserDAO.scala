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
            role varchar(20) not null
          )
        """.execute.apply()
      }
    }
  }


  def find(username: String): Option[User] = {
    DB readOnly { implicit session =>
      sql"select * from app_user where username = ${username}"
        .map(rs => User(rs.string("username"), rs.string("password"), rs.string("role")))
        .single.apply()
    }
  }

  def save(user: User): Unit = {
    DB autoCommit { implicit session =>
      sql"insert into app_user (username, password, role) values (${user.username}, ${user.password}, ${user.role})"
        .update.apply()
    }
  }


  // update password for a user
  def updatePassword(username: String, newPass: String): Unit = {
    DB autoCommit { implicit session =>
      sql"update app_user set password = ${newPass} where username = ${username}"
        .update.apply()
    }
  }
}