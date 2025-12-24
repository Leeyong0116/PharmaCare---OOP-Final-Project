package sunway.util
import scalikejdbc._
import sunway.model.Medication

trait Database {
  val derbyDriverClassname = "org.apache.derby.jdbc.EmbeddedDriver"

  val dbURL = "jdbc:derby:myPharmacyDB;create=true;"


  Class.forName(derbyDriverClassname)
  ConnectionPool.singleton(dbURL, "admin", "admin")


  given AutoSession: AutoSession = AutoSession
}

object Database extends Database {
  def setupDB() = {
    // Initialize DB if not exist
    if (!hasDBInitialize)
      Medication.initializeTable() // Initialize table
  }

  def hasDBInitialize: Boolean = {

    DB.getTable("Medication") match {
      case Some(x) => true
      case None => false
    }
  }
}
