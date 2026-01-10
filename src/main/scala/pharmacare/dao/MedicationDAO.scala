package pharmacare.dao

import pharmacare.model.Medication
import pharmacare.util.Database
import scalikejdbc.*
import java.sql.SQLException

/**
 * Data Access Object (DAO) for the Medication entity.
 * Implements the **DAO Pattern** to separate the business logic from the persistence layer.
 * This object is responsible for all CRUD (Create, Read, Update, Delete) operations
 * related to the pharmaceutical inventory table.
 */
object MedicationDAO extends Database with BaseDAO[Medication]:

  /**
   * Initializes the database schema for the medication inventory.
   * Executes a DDL (Data Definition Language) query to create the 'medication' table.
   *
   * It implements specific exception handling for Apache Derby (SQLState X0Y32)
   * to gracefully handle cases where the table already exists, ensuring the method
   * is idempotent.
   */
  def initializeTable(): Unit =
    DB autoCommit { implicit session =>
      try
        sql"""
          create table medication (
            id int generated always as identity primary key,
            name varchar(100) not null,
            brand varchar(100),
            form varchar(50),
            category varchar(100),
            symptoms varchar(200),
            description varchar(1000),
            price double,
            stock int,
            image_path varchar(200)
          )
        """.execute.apply()
        println("Table MEDICATION created successfully.")
      catch
        case e: SQLException if e.getSQLState == "X0Y32" =>
        // Exception suppression: Table already exists, safe to ignore.
        case e: Exception =>
          e.printStackTrace()
    }

  /**
   * Retrieves the complete inventory of medications from the database.
   * Maps the SQL `ResultSet` rows to domain `Medication` objects using the factory method.
   *
   * @return A list of all medication entities currently persisted.
   */
  override def getAll(): List[Medication] =
    DB readOnly { implicit session =>
      sql"select * from medication"
        .map(Medication.fromResultSet)
        .list.apply()
    }

  /**
   * Persists a new medication entity into the database.
   * Extracts values from the entity's reactive properties to populate the SQL INSERT statement.
   *
   * @param med The medication object to be saved.
   */
  override def save(med: Medication): Unit =
    DB autoCommit { implicit session =>
      sql"""
        insert into medication (name, brand, form, category, symptoms, description, price, stock, image_path)
        values (
          ${med.name.value},
          ${med.brand.value},
          ${med.form.value},
          ${med.category.value},
          ${med.symptoms.value},
          ${med.description.value},
          ${med.price.value},
          ${med.stock.value},
          ${med.imagePath.value}
        )
      """.update.apply()
    }

  /**
   * Updates the attributes of an existing medication record.
   * Uses the medication's name as the unique identifier (Primary Key logical equivalent)
   * to locate the record for modification.
   *
   * @param med The medication object containing updated values.
   */
  def update(med: Medication): Unit =
    DB autoCommit { implicit session =>
      sql"""
        update medication
        set brand = ${med.brand.value},
            form = ${med.form.value},
            category = ${med.category.value},
            symptoms = ${med.symptoms.value},
            description = ${med.description.value},
            price = ${med.price.value},
            stock = ${med.stock.value},
            image_path = ${med.imagePath.value}
        where name = ${med.name.value}
      """.update.apply()
    }

  /**
   * Removes a medication record from the persistent storage.
   *
   * @param name The unique name of the medication to delete.
   */
  override def delete(name: String): Unit =
    DB autoCommit { implicit session =>
      sql"delete from medication where name = $name".update.apply()
    }

end MedicationDAO