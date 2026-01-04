package pharmacare.util

import scalikejdbc.*
import pharmacare.dao.{UserDAO, CartItemDAO, MedicationDAO}
import pharmacare.model.{User, Medication}

trait Database:
  val derbyDriverClassname = "org.apache.derby.jdbc.EmbeddedDriver"
  val dbURL = "jdbc:derby:myPharmacyDB;create=true;"

  Class.forName(derbyDriverClassname)
  ConnectionPool.singleton(dbURL, "admin", "admin")

  given AutoSession: AutoSession = AutoSession
end Database

object Database extends Database {

  var hasDBInitialize: Boolean = false

  def setupDB(): Unit = {
    if (!hasDBInitialize) {


      MedicationDAO.initializeTable()
      UserDAO.initializeTable()
      CartItemDAO.initializeTable()


      if (UserDAO.find("admin").isEmpty) {
        // username, pass, role, address, state, age, gender
        UserDAO.save(User("admin", "admin123", "ADMIN", "HQ Tower", "Kuala Lumpur", 30, "Male"))
        println("Admin account created.")
      }


      if (UserDAO.find("user").isEmpty) {
        UserDAO.save(User("user", "user123", "USER", "No.123 Jalan ABC", "Selangor", 25, "Female"))
        println("User account created.")
      }

      hasDBInitialize = true
    }
  }
}