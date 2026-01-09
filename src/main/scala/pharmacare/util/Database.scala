package pharmacare.util

import scalikejdbc.*
import pharmacare.dao.{UserDAO, CartItemDAO, MedicationDAO, OrderDAO}
import pharmacare.model.{User, Medication}
import pharmacare.util.DatabaseSeeder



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
      OrderDAO.initializeTable()
      

      DatabaseSeeder.seed()
      
      hasDBInitialize = true
    }
  }
}