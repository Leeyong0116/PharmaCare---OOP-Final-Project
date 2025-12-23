package sunway.util
import scalikejdbc._
import sunway.model.Medication

trait Database {
  val derbyDriverClassname = "org.apache.derby.jdbc.EmbeddedDriver"

  val dbURL = "jdbc:derby:myPharmacyDB;create=true;"


  Class.forName(derbyDriverClassname)
  ConnectionPool.singleton(dbURL, "me", "mine")


  given AutoSession: AutoSession = AutoSession
}

object Database extends Database {
  def setupDB() = {

    if (!hasDBInitialize)
      Medication.initializeTable()
  }

  def hasDBInitialize: Boolean = {

    DB.getTable("Medication") match {
      case Some(x) => true
      case None => false
    }
  }
}
