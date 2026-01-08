package pharmacare.model

import scalafx.beans.property.{ObjectProperty, StringProperty, DoubleProperty}

case class Order(
                  id: Int,
                  username: String,
                  orderDate: String,
                  totalAmount: Double,
                  status: String,
                  paymentMethod: String
                )


case class OrderItem(
                      id: Int,
                      orderId: Int,
                      medName: String,
                      quantity: Int,
                      price: Double
                    )