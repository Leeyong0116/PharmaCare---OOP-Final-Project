package pharmacare.dao

import pharmacare.model.{CartItem, Medication}
import pharmacare.util.Database
import scalikejdbc.*


object CartItemDAO extends Database {

  def initializeTable(): Unit = {
    DB autoCommit { implicit session =>

      if (DB.getTable("CART_ITEM").isEmpty) {
        sql"""
          create table cart_item (
            id int generated always as identity primary key,
            username varchar(64) not null,
            med_name varchar(100) not null,
            quantity int not null
          )
        """.execute.apply()
      }
    }
  }

  def upsert(username: String, medName: String, qtyToAdd: Int): Unit = {
    DB autoCommit { implicit session =>
      val existingQty = sql"select quantity from cart_item where username = $username and med_name = $medName"
        .map(rs => rs.int("quantity")).single.apply()

      if (existingQty.isDefined) {
        val newQty = existingQty.get + qtyToAdd
        sql"update cart_item set quantity = $newQty where username = $username and med_name = $medName".update.apply()
      } else {
        sql"insert into cart_item (username, med_name, quantity) values ($username, $medName, $qtyToAdd)".update.apply()
      }
    }
  }

  def getItemsForUser(username: String): List[(Medication, Int)] = {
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
  }

  def clearCart(username: String): Unit = {
    DB autoCommit { implicit session =>
      sql"delete from cart_item where username = $username".update.apply()
    }
  }
}