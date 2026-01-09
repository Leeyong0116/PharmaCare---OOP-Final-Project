package pharmacare.dao

import pharmacare.model.{User, Admin, Customer}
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
      sql"select * from app_user where username = $username"
        .map(rs => fromResultSet(rs))
        .single.apply()
    }
  }


  def save(user: User): Unit = {
    DB autoCommit { implicit session =>
      user match {
        case a: Admin =>
          sql"""
            insert into app_user (username, password, role, address, state, age, gender)
            values (${a.username.value}, ${a.password.value}, 'ADMIN', null, null, null, null)
          """.update.apply()

        case c: Customer =>
          sql"""
            insert into app_user (username, password, role, address, state, age, gender)
            values (${c.username.value}, ${c.password.value}, 'CUSTOMER', 
                    ${c.address.value}, ${c.state.value}, ${c.age.value}, ${c.gender.value})
          """.update.apply()
      }
    }
  }


  def update(user: User): Unit = {
    DB autoCommit { implicit session =>
      user match {
        case c: Customer =>
          sql"""
            update app_user
            set password = ${c.password.value},
                address = ${c.address.value},
                state = ${c.state.value},
                age = ${c.age.value},
                gender = ${c.gender.value}
            where username = ${c.username.value}
          """.update.apply()

        case a: Admin =>
          sql"update app_user set password = ${a.password.value} where username = ${a.username.value}".update.apply()
      }
    }
  }

  def updatePassword(username: String, newPass: String): Unit = {
    DB autoCommit { implicit session =>
      sql"update app_user set password = ${newPass} where username = ${username}"
        .update.apply()
    }
  }


  private def fromResultSet(rs: WrappedResultSet): User = {
    val role = rs.string("role")
    val name = rs.string("username")
    val pass = rs.string("password")

    if (role == "ADMIN") {
      new Admin(name, pass)
    } else {
      new Customer(
        name,
        pass,
        rs.stringOpt("address").getOrElse(""),
        rs.stringOpt("state").getOrElse("Selangor"),
        rs.intOpt("age").getOrElse(0),
        rs.stringOpt("gender").getOrElse("N/A")
      )
    }
  }
}