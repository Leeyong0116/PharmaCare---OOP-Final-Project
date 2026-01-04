package pharmacare.util

import scalikejdbc.*
import pharmacare.dao.{UserDAO, CartItemDAO, MedicationDAO} // ✅ 引入 MedicationDAO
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
        UserDAO.save(User("admin", "admin123", "ADMIN"))
        UserDAO.save(User("user", "user123", "USER"))
      }

      hasDBInitialize = true
    }
  }
}