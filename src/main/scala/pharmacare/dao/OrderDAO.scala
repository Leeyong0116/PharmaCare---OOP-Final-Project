package pharmacare.dao

import pharmacare.model.{Order, OrderItem, CartItem}
import pharmacare.util.Database
import scalikejdbc.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Data Access Object (DAO) for managing Order persistence.
 * This object encapsulates the complex logic required to store sales transactions,
 * including the management of relational integrity between Orders and OrderItems,
 * as well as handling atomic stock updates.
 */
object OrderDAO extends Database:

  /**
   * Initializes the database schema for the order management subsystem.
   * This method defines two relational tables:
   * 1. `app_order`: Stores the header information for a transaction.
   * 2. `order_item`: Stores the specific line items associated with an order.
   *
   * It ensures the 'One-to-Many' relationship structure is established.
   */
  def initializeTable(): Unit =
    DB autoCommit { implicit session =>
      if DB.getTable("APP_ORDER").isEmpty then
        sql"""
          create table app_order (
            id int not null generated always as identity primary key,
            username varchar(64) not null,
            order_date varchar(64) not null,
            total_amount double not null,
            status varchar(20),
            payment_method varchar(50)
          )
        """.execute.apply()

      if DB.getTable("ORDER_ITEM").isEmpty then
        sql"""
          create table order_item (
            id int not null generated always as identity primary key,
            order_id int not null,
            med_name varchar(100) not null,
            quantity int not null,
            price double not null
          )
        """.execute.apply()
    }

  /**
   * Retrieves all orders recorded in the system.
   * Typically used for administrative reporting or analytical dashboards.
   *
   * @return A list of all Order entities, sorted by ID in descending order (newest first).
   */
  def getAllOrders(): List[Order] =
    DB readOnly { implicit session =>
      sql"select * from app_order order by id desc"
        .map(rs => Order(
          rs.int("id"),
          rs.string("username"),
          rs.string("order_date"),
          rs.double("total_amount"),
          rs.string("status"),
          rs.string("payment_method")
        )).list.apply()
    }

  /**
   * Retrieves all individual line items across all orders.
   * Useful for analyzing product sales performance.
   *
   * @return A flat list of all OrderItems.
   */
  def getAllOrderItems(): List[OrderItem] =
    DB readOnly { implicit session =>
      sql"select * from order_item"
        .map(rs => OrderItem(
          rs.int("id"),
          rs.int("order_id"),
          rs.string("med_name"),
          rs.int("quantity"),
          rs.double("price")
        )).list.apply()
    }

  /**
   * Executes a complex transaction to create a new order.
   * This method performs three distinct operations within a single **Atomic Transaction**:
   * 1. Inserts the main Order record.
   * 2. Iterates through the cart to insert specific OrderItems.
   * 3. Decrements the stock level in the `medication` table for each item.
   *
   * If any step fails, the entire transaction rolls back to ensure data consistency.
   *
   * @param username The identifier of the purchasing user.
   * @param cartItems The collection of items currently in the user's cart.
   * @param total The calculated total cost of the transaction.
   * @param paymentMethod The selected payment method string.
   * @return The generated Primary Key (ID) of the new order, or -1 if the transaction failed.
   */
  def createOrder(username: String, cartItems: Seq[CartItem], total: Double, paymentMethod: String): Int =
    try
      var generatedId = -1

      DB localTx { implicit session =>
        // Generate current timestamp for the record
        val now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))

        // 1. Insert Order Header and retrieve generated ID
        generatedId =
          sql"""
            insert into app_order (username, order_date, total_amount, status, payment_method)
            values ($username, $now, $total, 'Completed', $paymentMethod)
          """.updateAndReturnGeneratedKey.apply().toInt

        // 2. Process Cart Items
        cartItems.foreach { item =>
          val medName = item.medication.name.value
          val buyQty = item.quantity.value

          // Insert Line Item
          sql"""
              insert into order_item (order_id, med_name, quantity, price)
              values ($generatedId, $medName, $buyQty, ${item.medication.price.value})
            """.update.apply()

          // 3. Update Inventory (Stock Decrement)
          sql"""
              update medication
              set stock = stock - $buyQty
              where name = $medName
            """.update.apply()
        }
      }
      generatedId
    catch
      case e: Exception =>
        e.printStackTrace()
        -1

  /**
   * Retrieves the purchase history for a specific user.
   * This method performs a hierarchical fetch:
   * 1. Fetches all orders belonging to the user.
   * 2. For each order, fetches the associated list of items.
   *
   * @param username The identifier of the user.
   * @return A list of tuples, where each tuple contains an Order and its corresponding list of OrderItems.
   */
  def getHistory(username: String): List[(Order, List[OrderItem])] =
    DB readOnly { implicit session =>
      val orders = sql"select * from app_order where username = $username order by id desc"
        .map(rs => Order(
          rs.int("id"),
          rs.string("username"),
          rs.string("order_date"),
          rs.double("total_amount"),
          rs.string("status"),
          rs.string("payment_method")
        )).list.apply()

      orders.map { order =>
        val items = sql"select * from order_item where order_id = ${order.id}"
          .map(rs => OrderItem(
            rs.int("id"),
            rs.int("order_id"),
            rs.string("med_name"),
            rs.int("quantity"),
            rs.double("price")
          )).list.apply()

        (order, items)
      }
    }

end OrderDAO