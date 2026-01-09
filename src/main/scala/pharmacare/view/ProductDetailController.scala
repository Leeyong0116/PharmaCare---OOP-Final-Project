package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, Spinner, SpinnerValueFactory}
import javafx.scene.image.ImageView
import pharmacare.model.Medication
import pharmacare.MyApp
import pharmacare.util.{ImageUtil, FormatUtil, CartUtil}
import scalafx.Includes.*

class ProductDetailController:

  @FXML var productImage: ImageView = _
  @FXML var brandLabel: Label = _
  @FXML var categoryLabel: Label = _
  @FXML var nameLabel: Label = _
  @FXML var priceLabel: Label = _
  @FXML var descriptionLabel: Label = _
  @FXML var stockLabel: Label = _
  @FXML var formLabel: Label = _
  @FXML var symptomsLabel: Label = _
  @FXML var qtySpinner: Spinner[Int] = _

  var selectedMed: Option[Medication] = None

  @FXML
  def initialize(): Unit =
    qtySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1).asInstanceOf[SpinnerValueFactory[Int]])

  def setProduct(med: Medication): Unit =
    this.selectedMed = Some(med)
    nameLabel.text = med.name.value
    brandLabel.text = med.brand.value.toUpperCase()
    categoryLabel.text = med.category.value.toUpperCase()
    formLabel.text = med.form.value
    symptomsLabel.text = med.symptoms.value 
    descriptionLabel.text = if med.description.value.isEmpty then "No description." else med.description.value
    priceLabel.text = FormatUtil.formatPrice(med.price.value)
    productImage.image = ImageUtil.loadProductImage(med.imagePath.value)
    updateStockDisplay(med)
    resetSpinner(med)

  @FXML def handleAddToCart(): Unit =
    selectedMed.foreach { med =>
      CartUtil.handleAddToCart(med, qtySpinner.value.value) {
        updateStockDisplay(med); resetSpinner(med)
      }
    }

  private def updateStockDisplay(med: Medication): Unit =
    if med.stock.value > 0 then
      stockLabel.text = s"${med.stock.value} units available"
      stockLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;")
    else
      stockLabel.text = "Out of Stock"
      stockLabel.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;")

  private def resetSpinner(med: Medication): Unit =
    val max = if med.stock.value > 0 then med.stock.value else 1
    qtySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, max, 1).asInstanceOf[SpinnerValueFactory[Int]])

  @FXML def handleBack(): Unit = MyApp.showMainScreen()

end ProductDetailController