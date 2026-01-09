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

class ProductCard(med: Medication, onRefreshNeeded: () => Unit) extends VBox:

 
  prefWidth = 200
  styleClass.add("product-card")
  style = "-fx-cursor: hand;"

  onMouseClicked = e => MyApp.showProductDetail(med)
  
  private val imageView = new ImageView:
    fitHeight = 100
    fitWidth = 100
    preserveRatio = true
    image = ImageUtil.loadProductImage(med.imagePath.value)

  private val qtySpinner = new Spinner[Int](1, 100, 1)
  qtySpinner.editable = true
  qtySpinner.prefWidth = 80
  qtySpinner.styleClass.add("qty-spinner")
  qtySpinner.onMouseClicked = e => e.consume()
  
  children = List(
    imageView,
    new Label(med.name.value) { styleClass.add("card-title") },
    new Label(FormatUtil.formatPrice(med.price.value)) { styleClass.add("card-price") },
    new Label(s"Stock: ${med.stock.value}") { styleClass.add("card-stock") },
    
    new HBox:
      alignment = Pos.Center; spacing = 10
      children = List(new Label("Qty:") { styleClass.add("card-label") }, qtySpinner)
    ,
    
    new HBox:
      spacing = 10; alignment = Pos.Center
      children = List(createAddButton(), createDeleteButton())
    ,
    
    createEditButton()
  )


  private def createAddButton(): Button =
    new Button("Add to Cart"):
      styleClass.add("btn-add-cart")
      onMouseClicked = e => e.consume()
      onAction = e =>
        e.consume()
        CartUtil.handleAddToCart(med, qtySpinner.value.value):
          qtySpinner.valueFactory.value.setValue(1)
          onRefreshNeeded()

  private def createDeleteButton(): Button =
    new Button("Delete"):
      styleClass.add("btn-delete")
      visible = MyApp.isAdmin; managed = MyApp.isAdmin
      onMouseClicked = e => e.consume()
      onAction = e =>
        e.consume()
        if AlertUtil.showConfirmation("Delete", s"Delete ${med.name.value}?", "Sure?") then
          MedicationDAO.delete(med.name.value)
          onRefreshNeeded()

  private def createEditButton(): Button =
    new Button("Edit Product"):
      style = "-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 10;"
      maxWidth = Double.MaxValue
      visible = MyApp.isAdmin; managed = MyApp.isAdmin

      onMouseClicked = e => e.consume()
      onAction = e =>
        e.consume()
        if MyApp.showMedicationEditDialog(Some(med)) then onRefreshNeeded()

end ProductCard