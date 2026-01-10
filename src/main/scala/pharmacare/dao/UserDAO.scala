package pharmacare.dao

import pharmacare.model.{User, Admin, Customer}
import pharmacare.util.Database
import scalikejdbc.*

/**
 * Data Access Object (DAO) for the User entity.
 * This object implements the **DAO Pattern**, providing an abstract interface for
 * database CRUD (Create, Read, Update, Delete) operations. It specifically handles
 * the **Object-Relational Mapping (ORM)** for the polymorphic `User` class hierarchy,
 * distinguishing between `Admin` and `Customer` records within a single database table.
 */
object UserDAO extends Database:

  /**
   * Initializes the database schema for user storage.
   * Executes a Data Definition Language (DDL) query to create the `app_user` table
   * if it does not already exist. The schema accommodates fields for both Admin
   * and Customer types using a single-table inheritance strategy (nullable columns).
   */
  def initializeTable(): Unit =
    DB autoCommit { implicit session =>
      if DB.getTable("APP_USER").isEmpty then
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

  /**
   * Retrieves a specific user by their unique username.
   * Uses the `fromResultSet` helper to polymorphically instantiate the correct
   * subclass (Admin or Customer) based on the 'role' column.
   *
   * @param username The unique identifier to search for.
   * @return An `Option[User]` containing the user object if found, or `None` otherwise.
   */
  def find(username: String): Option[User] =
    DB readOnly { implicit session =>
      sql"select * from app_user where username = $username"
        .map(rs => fromResultSet(rs))
        .single.apply()
    }

  /**
   * Persists a new user entity into the database.
   * Uses **Pattern Matching** to inspect the runtime type of the User object
   * (`Admin` vs `Customer`) and executes the appropriate SQL INSERT statement.
   *
   * @param user The user object to be saved.
   */
  def save(user: User): Unit =
    DB autoCommit { implicit session =>
      user match
        case a: Admin =>
          // Admins have null values for customer-specific demographics
          sql"""
            insert into app_user (username, password, role, address, state, age, gender)
            values (${a.username.value}, ${a.password.value}, 'ADMIN', null, null, null, null)
          """.update.apply()

        case c: Customer =>
          // Customers persist full demographic data
          sql"""
            insert into app_user (username, password, role, address, state, age, gender)
            values (${c.username.value}, ${c.password.value}, 'CUSTOMER',
                    ${c.address.value}, ${c.state.value}, ${c.age.value}, ${c.gender.value})
          """.update.apply()
    }

  /**
   * Updates an existing user's details.
   * Similar to the save method, this utilizes pattern matching to determine
   * which fields require updating based on the user's specific role.
   *
   * @param user The user object containing updated data.
   */
  def update(user: User): Unit =
    DB autoCommit { implicit session =>
      user match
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
          // Admins can only update their password via this method
          sql"update app_user set password = ${a.password.value} where username = ${a.username.value}".update.apply()
    }

  /**
   * Specific utility method to update just the password field.
   * Useful for "Change Password" functionality where full object retrieval is unnecessary.
   *
   * @param username The identifier of the user.
   * @param newPass The new password string (hashed ideally, plain text here per scope).
   */
  def updatePassword(username: String, newPass: String): Unit =
    DB autoCommit { implicit session =>
      sql"update app_user set password = ${newPass} where username = ${username}"
        .update.apply()
    }

  /**
   * Factory method to map a SQL ResultSet row to a Scala User object.
   * Handles the logic for checking the 'role' column and returning the
   * appropriate concrete class (`Admin` or `Customer`).
   * It also safely handles NULL database values using `getOrElse`.
   */
  private def fromResultSet(rs: WrappedResultSet): User =
    val role = rs.string("role")
    val name = rs.string("username")
    val pass = rs.string("password")

    if role == "ADMIN" then
      new Admin(name, pass)
    else
      new Customer(
        name,
        pass,
        rs.stringOpt("address").getOrElse(""),
        rs.stringOpt("state").getOrElse("Selangor"),
        rs.intOpt("age").getOrElse(0),
        rs.stringOpt("gender").getOrElse("N/A")
      )

end UserDAO