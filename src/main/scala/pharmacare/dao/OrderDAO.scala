package pharmacare.dao

import pharmacare.model.{Order, OrderItem, CartItem}
import pharmacare.util.Database
import scalikejdbc.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object OrderDAO extends Database:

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

  def createOrder(username: String, cartItems: Seq[CartItem], total: Double, paymentMethod: String): Int =
    try
      var generatedId = -1

      DB localTx { implicit session =>
        // check stock before order
        val now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))

        generatedId =
          sql"""
            insert into app_order (username, order_date, total_amount, status, payment_method)
            values ($username, $now, $total, 'Completed', $paymentMethod)
          """.updateAndReturnGeneratedKey.apply().toInt

        cartItems.foreach { item =>
          val medName = item.medication.name.value
          val buyQty = item.quantity.value

          sql"""
              insert into order_item (order_id, med_name, quantity, price)
              values ($generatedId, $medName, $buyQty, ${item.medication.price.value})
            """.update.apply()

          // decrement stock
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