package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.layout.VBox
import pharmacare.MyApp
import pharmacare.dao.OrderDAO
import pharmacare.model.{Order, OrderItem}
import pharmacare.util.FormatUtil
import scalafx.scene.layout.{VBox as ScalaVBox, HBox as ScalaHBox, Priority}
import scalafx.scene.control.{Label as ScalaLabel}
import scalafx.geometry.{Pos, Insets}

class OrderHistoryController:

  @FXML var historyContainer: VBox = _

  @FXML
  def initialize(): Unit = {
    loadHistory()
  }

  def loadHistory(): Unit = {
    val sContainer = new ScalaVBox(historyContainer)
    sContainer.children.clear()

    val user = MyApp.currentUser.getOrElse(return)

    val history = OrderDAO.getHistory(user.username)

    if (history.isEmpty) {
      val emptyLabel = new ScalaLabel("No orders found.")
      
      emptyLabel.styleClass.add("empty-history-label")
      sContainer.children.add(emptyLabel)
    } else {
      history.foreach { case (order, items) =>
        sContainer.children.add(createOrderCard(order, items))
      }
    }
  }


  def createOrderCard(order: Order, items: List[OrderItem]): ScalaVBox = {
    new ScalaVBox {
    
      styleClass.add("order-card")
      spacing = 10

      children = List(
      
        new ScalaHBox {
          alignment = Pos.CenterLeft
          spacing = 15
          children = List(
        
            new ScalaLabel(s"Date: ${order.orderDate}") {
              styleClass.add("order-date") 
            },
         
            new ScalaLabel(order.status) {
              styleClass.add("order-status")
            },

            new ScalaLabel(s"(${order.paymentMethod})") {
              style = "-fx-text-fill: #888; -fx-font-size: 12px; -fx-padding: 2 0 0 5;"
            },

            new ScalaHBox {
              hgrow = Priority.Always
              alignment = Pos.CenterRight
              children = new ScalaLabel(s"Total: ${FormatUtil.formatPrice(order.totalAmount)}") {
                styleClass.add("order-total") 
              }
            }
          )
        },

  
        new ScalaLabel("------------------------------------------------------") {
          styleClass.add("separator-line") 
        },

     
        new ScalaVBox {
          spacing = 8
          children = items.map { item =>
            new ScalaHBox {
              spacing = 10
              children = List(
                new ScalaLabel(s"• ${item.medName}") {
                  prefWidth = 250
                  styleClass.add("item-text") 
                },
                new ScalaLabel(s"x${item.quantity}") {
                  styleClass.add("item-text") 
                },
                new ScalaHBox {
                  hgrow = Priority.Always
                  alignment = Pos.CenterRight
                  children = new ScalaLabel(FormatUtil.formatPrice(item.price)) {
                    styleClass.add("item-price") 
                  }
                }
              )
            }
          }
        }
      )
    }
  }

  @FXML
  def handleBack(): Unit = {
    MyApp.showMainScreen()
  }

end OrderHistoryController