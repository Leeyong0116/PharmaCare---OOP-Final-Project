package pharmacare.model

import scalafx.beans.property.{ObjectProperty, StringProperty, DoubleProperty}

/**
 * Case class representing a finalized sales transaction.
 * Acts as a Data Transfer Object (DTO) mapping to the 'app_order' database table.
 * * @param id The unique identifier (Primary Key) of the order.
 * @param username The identifier of the user who placed the order.
 * @param orderDate The timestamp string indicating when the order was created.
 * @param totalAmount The final monetary value of the transaction.
 * @param status The current state of the order (e.g., "Completed").
 * @param paymentMethod The method used for payment (e.g., "Credit Card").
 */
case class Order(
                  id: Int,
                  username: String,
                  orderDate: String,
                  totalAmount: Double,
                  status: String,
                  paymentMethod: String
                )

/**
 * Case class representing a specific line item within an order.
 * Maps to the 'order_item' database table and establishes a Many-to-One relationship 
 * with the Order entity.
 * * @param id The unique identifier (Primary Key) of the item record.
 * @param orderId The Foreign Key linking this item to a specific Order.
 * @param medName The name of the medication at the time of purchase (Snapshot).
 * @param quantity The number of units purchased.
 * @param price The price per unit at the time of purchase (Snapshot).
 */
case class OrderItem(
                      id: Int,
                      orderId: Int,
                      medName: String,
                      quantity: Int,
                      price: Double
                    )