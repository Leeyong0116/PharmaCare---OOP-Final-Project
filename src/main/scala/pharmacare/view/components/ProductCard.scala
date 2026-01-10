package pharmacare.view.components

import scalafx.Includes.*
import scalafx.scene.layout.{VBox, HBox}
import scalafx.scene.control.{Label, Button, Spinner}
import scalafx.scene.image.ImageView
import scalafx.geometry.Pos
import pharmacare.model.Medication
import pharmacare.util.{FormatUtil, ImageUtil, CartUtil, AlertUtil}
import pharmacare.dao.MedicationDAO
import pharmacare.MyApp

/**
 * A custom UI component representing a single medication product card.
 * This class encapsulates the visual representation (image, price, stock) and
 * interactive elements (add to cart, edit, delete) for a specific medication.
 * It extends VBox to arrange these elements vertically.
 *
 * @param med The medication model object containing data to be displayed.
 * @param onRefreshNeeded A callback function to trigger a UI refresh in the parent container
 * when the product state changes (e.g., after deletion or editing).
 */
class ProductCard(med: Medication, onRefreshNeeded: () => Unit) extends VBox:

  // Component configuration
  prefWidth = 200
  styleClass.add("product-card")
  style = "-fx-cursor: hand;" // Changes cursor to hand icon to indicate clickability

  // Event Handler: Navigates to the product detail view when the card is clicked.
  onMouseClicked = e => MyApp.showProductDetail(med)

  // Image View: Displays the product image loaded from the specified path.
  private val imageView = new ImageView:
    fitHeight = 100
    fitWidth = 100
    preserveRatio = true
    image = ImageUtil.loadProductImage(med.imagePath.value)

  // Quantity Spinner: Allows users to select purchase quantity (1 to 100).
  private val qtySpinner = new Spinner[Int](1, 100, 1)
  qtySpinner.editable = true
  qtySpinner.prefWidth = 80
  qtySpinner.styleClass.add("qty-spinner")
  // Consume click events to prevent triggering the card's main click handler.
  qtySpinner.onMouseClicked = e => e.consume()

  // Layout Composition: Add all child nodes to the VBox.
  children = List(
    imageView,
    new Label(med.name.value) { styleClass.add("card-title") },
    new Label(FormatUtil.formatPrice(med.price.value)) { styleClass.add("card-price") },
    new Label(s"Stock: ${med.stock.value}") { styleClass.add("card-stock") },

    // Quantity Selection Row
    new HBox:
      alignment = Pos.Center
      spacing = 10
      children = List(new Label("Qty:") { styleClass.add("card-label") }, qtySpinner)
    ,

    // Action Buttons Row (Add / Delete)
    new HBox:
      spacing = 10
      alignment = Pos.Center
      children = List(createAddButton(), createDeleteButton())
    ,

    // Admin-only Edit Button
    createEditButton()
  )

  /**
   * Creates the "Add to Cart" button.
   * Handles the logic for validating stock and adding the item to the shopping cart.
   */
  private def createAddButton(): Button =
    new Button("Add to Cart"):
      styleClass.add("btn-add-cart")
      onMouseClicked = e => e.consume() // Prevent propagation to card click
      onAction = e =>
        e.consume()
        // Execute cart addition logic via utility class
        CartUtil.handleAddToCart(med, qtySpinner.value.value):
          // Callback on success: Reset spinner and refresh UI if needed
          qtySpinner.valueFactory.value.setValue(1)
          onRefreshNeeded()

  /**
   * Creates the "Delete" button.
   * Visible only to Administrators. Handles database deletion with confirmation.
   */
  private def createDeleteButton(): Button =
    new Button("Delete"):
      styleClass.add("btn-delete")
      // Visibility Control based on Admin privileges
      visible = MyApp.isAdmin
      managed = MyApp.isAdmin

      onMouseClicked = e => e.consume()
      onAction = e =>
        e.consume()
        // Show confirmation dialog before deletion
        if AlertUtil.showConfirmation("Delete", s"Delete ${med.name.value}?", "Sure?") then
          MedicationDAO.delete(med.name.value)
          onRefreshNeeded()

  /**
   * Creates the "Edit Product" button.
   * Visible only to Administrators. Opens the edit dialog.
   */
  private def createEditButton(): Button =
    new Button("Edit Product"):
      style = "-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 10;"
      maxWidth = Double.MaxValue
      visible = MyApp.isAdmin
      managed = MyApp.isAdmin

      onMouseClicked = e => e.consume()
      onAction = e =>
        e.consume()
        // Open the modal dialog and refresh if changes were made
        if MyApp.showMedicationEditDialog(Some(med)) then onRefreshNeeded()

end ProductCard