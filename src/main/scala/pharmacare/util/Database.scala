package pharmacare.util
import scalikejdbc.*
import pharmacare.model.{Medication, MedicationDAO}

trait Database:
  val derbyDriverClassname = "org.apache.derby.jdbc.EmbeddedDriver"
  val dbURL = "jdbc:derby:myPharmacyDB;create=true;"
  
  Class.forName(derbyDriverClassname)
  ConnectionPool.singleton(dbURL, "admin", "admin")
  
  given AutoSession: AutoSession = AutoSession
end Database


object Database extends Database:
  def setupDB() =
    // Initialize DB if not exist
    if (!hasDBInitialize)
      MedicationDAO.initializeTable() // Initialize table

  def hasDBInitialize: Boolean = {
    // Check if table exists
    DB.getTable("Medication") match {
      case Some(x) => true
      case None => false
    }
  }
end Database
