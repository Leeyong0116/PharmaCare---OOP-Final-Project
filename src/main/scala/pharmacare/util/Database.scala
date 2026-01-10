package pharmacare.util

import scalikejdbc.*
import pharmacare.dao.{UserDAO, CartItemDAO, MedicationDAO, OrderDAO}
import pharmacare.model.{User, Medication}
import pharmacare.util.DatabaseSeeder

/**
 * Database Configuration Trait.
 * Establishes the connection parameters and initializes the Connection Pool
 * using the Apache Derby embedded driver.
 */
trait Database:
  val derbyDriverClassname = "org.apache.derby.jdbc.EmbeddedDriver"
  val dbURL = "jdbc:derby:myPharmacyDB;create=true;"

  // Load the JDBC driver and initialize the Singleton Connection Pool
  Class.forName(derbyDriverClassname)
  ConnectionPool.singleton(dbURL, "admin", "admin")

  // Implicit session provider for ScalikeJDBC operations
  given AutoSession: AutoSession = AutoSession

/**
 * Singleton Database Object.
 * Acts as the central entry point for database initialization and table schema generation.
 */
object Database extends Database:

  // Flag to ensure the initialization process occurs only once per application lifecycle
  var hasDBInitialize: Boolean = false

  /**
   * Sets up the database environment.
   * This method executes the DDL (Data Definition Language) statements to create tables
   * and invokes the seeding utility to populate initial datasets.
   *
   * It implements an idempotency check using the `hasDBInitialize` flag to prevent
   * redundant initialization calls.
   */
  def setupDB(): Unit =
    if !hasDBInitialize then

      // Initialize Schema (Create Tables)
      MedicationDAO.initializeTable()
      UserDAO.initializeTable()
      CartItemDAO.initializeTable()
      OrderDAO.initializeTable()

      // Populate Database with Initial/Mock Data
      DatabaseSeeder.seed()

      hasDBInitialize = true

end Database