package pharmacare.view.components

import scalafx.Includes.*
import scalafx.scene.layout.{VBox, HBox, Priority}
import scalafx.scene.control.{Label, Button}
import scalafx.geometry.{Pos, Insets}
import pharmacare.model.{Order, OrderItem}
import pharmacare.util.FormatUtil

/**
 * A custom UI component representing a single order history entry.
 * Encapsulates the visual layout for order details, items, and actions.
 *
 * @param order The order metadata.
 * @param items The list of items in the order.
 * @param onDownload A callback function to handle the receipt download action.
 */
class OrderCard(order: Order, items: List[OrderItem], onDownload: (Order, List[OrderItem]) => Unit) extends VBox:

  styleClass.add("order-card")
  spacing = 10

  children = List(
    // === 1. Header Section (Date, Status, Total) ===
    new HBox:
      alignment = Pos.CenterLeft
      spacing = 15
      children = List(
        new Label(s"Date: ${order.orderDate}") { styleClass.add("order-date") },
        new Label(order.status) { styleClass.add("order-status") },
        new Label(s"(${order.paymentMethod})"):
          style = "-fx-text-fill: #888; -fx-font-size: 12px; -fx-padding: 2 0 0 5;"
        ,
        // Spacer to push Total to the right
        new HBox:
          hgrow = Priority.Always
          alignment = Pos.CenterRight
          children = new Label(s"Total: ${FormatUtil.formatPrice(order.totalAmount)}") { styleClass.add("order-total") }
      )
    ,

    // Separator Line
    new Label("------------------------------------------------------") { styleClass.add("separator-line") },

    // === 2. Items List Section ===
    new VBox:
      spacing = 8
      children = items.map { item =>
        new HBox:
          spacing = 10
          children = List(
            new Label(s"• ${item.medName}"):
              prefWidth = 250
              styleClass.add("item-text")
            ,
            new Label(s"x${item.quantity}") { styleClass.add("item-text") },
            new HBox:
              hgrow = Priority.Always
              alignment = Pos.CenterRight
              children = new Label(FormatUtil.formatPrice(item.price)) { styleClass.add("item-price") }
          )
      }
    ,

    // Separator Line
    new Label("------------------------------------------------------") { styleClass.add("separator-line") },

    // === 3. Footer Section (Download Button) ===
    new HBox:
      alignment = Pos.CenterRight
      children = new Button("Download Receipt"):
        styleClass.add("white-button")
        style = "-fx-font-size: 12px; -fx-padding: 5 15;"
        // Trigger the callback function provided by the controller
        onAction = _ => onDownload(order, items)
  )

end OrderCard