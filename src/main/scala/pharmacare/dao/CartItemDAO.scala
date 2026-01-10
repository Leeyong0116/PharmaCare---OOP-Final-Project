package pharmacare.dao

import pharmacare.model.{CartItem, Medication}
import pharmacare.util.Database
import scalikejdbc.*

/**
 * Data Access Object (DAO) for managing the persistence of shopping cart data.
 * This object ensures that a user's cart state is preserved across sessions (persistence)
 * rather than being lost when the application closes. It acts as an intermediary
 * between the ephemeral in-memory `Cart` object and the durable database storage.
 */
object CartItemDAO extends Database:

  /**
   * Initializes the database schema for cart persistence.
   * Creates the 'cart_item' table to store the relationship between a user,
   * a specific medication, and the desired quantity.
   */
  def initializeTable(): Unit =
    DB autoCommit { implicit session =>

      if DB.getTable("CART_ITEM").isEmpty then
        sql"""
          create table cart_item (
            id int generated always as identity primary key,
            username varchar(64) not null,
            med_name varchar(100) not null,
            quantity int not null
          )
        """.execute.apply()
    }

  /**
   * Performs an "Upsert" (Update or Insert) operation for a cart item.
   * * Logic:
   * 1. Checks if the specific medication is already in the user's cart.
   * 2. If it exists (Update), the new quantity is added to the existing total.
   * 3. If it does not exist (Insert), a new record is created.
   *
   * @param username The identifier of the user.
   * @param medName The unique name of the medication.
   * @param qtyToAdd The quantity to add to the cart.
   */
  def upsert(username: String, medName: String, qtyToAdd: Int): Unit =
    DB autoCommit { implicit session =>
      // Check for existence
      val existingQty = sql"select quantity from cart_item where username = $username and med_name = $medName"
        .map(rs => rs.int("quantity")).single.apply()

      if existingQty.isDefined then
        // Case: Item exists, increment quantity
        val newQty = existingQty.get + qtyToAdd
        sql"update cart_item set quantity = $newQty where username = $username and med_name = $medName".update.apply()
      else
        // Case: New item, insert record
        sql"insert into cart_item (username, med_name, quantity) values ($username, $medName, $qtyToAdd)".update.apply()
    }

  /**
   * Retrieves the full cart contents for a specific user.
   * Executes a **SQL JOIN** operation between the 'cart_item' table and the 'medication'
   * table. This allows the application to reconstruct the full `Medication` object
   * (price, description, etc.) alongside the quantity stored in the cart table.
   *
   * @param username The identifier of the user.
   * @return A list of tuples, each containing the full Medication object and the cart quantity.
   */
  def getItemsForUser(username: String): List[(Medication, Int)] =
    DB readOnly { implicit session =>
      sql"""
        select m.*, c.quantity
        from cart_item c
        join medication m on c.med_name = m.name
        where c.username = $username
      """
        .map(rs => (Medication.fromResultSet(rs), rs.int("quantity")))
        .list.apply()
    }

  /**
   * Clears the user's cart.
   * Typically invoked after a successful checkout order creation to reset the state.
   *
   * @param username The identifier of the user.
   */
  def clearCart(username: String): Unit =
    DB autoCommit { implicit session =>
      sql"delete from cart_item where username = $username".update.apply()
    }

end CartItemDAO