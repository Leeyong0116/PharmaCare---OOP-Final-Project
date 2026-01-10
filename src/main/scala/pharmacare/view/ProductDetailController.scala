package pharmacare.view

import javafx.fxml.FXML
import javafx.scene.control.{Label, Spinner, SpinnerValueFactory}
import javafx.scene.image.ImageView
import pharmacare.model.Medication
import pharmacare.MyApp
import pharmacare.util.{ImageUtil, FormatUtil, CartUtil}
import scalafx.Includes.*

/**
 * Controller class for the Product Detail View.
 * Displays comprehensive information about a specific medication, including
 * description, symptoms, and real-time stock status. Allows the user to add the item to the cart.
 */
class ProductDetailController:

  // UI Components linked via FXML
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

  // Holds the reference to the medication currently being viewed
  var selectedMed: Option[Medication] = None

  /**
   * Initializes the controller class.
   * Sets up the quantity spinner with a default value factory.
   */
  @FXML
  def initialize(): Unit =
    qtySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1).asInstanceOf[SpinnerValueFactory[Int]])

  /**
   * Injects the medication data into the view.
   * This method is called by the navigation logic to populate the UI fields.
   *
   * @param med The medication object containing details to display.
   */
  def setProduct(med: Medication): Unit =
    this.selectedMed = Some(med)

    // Bind data properties to UI Labels
    nameLabel.text = med.name.value
    brandLabel.text = med.brand.value.toUpperCase()
    categoryLabel.text = med.category.value.toUpperCase()
    formLabel.text = med.form.value
    symptomsLabel.text = med.symptoms.value

    // Handle empty descriptions gracefully
    descriptionLabel.text = if med.description.value.isEmpty then "No description." else med.description.value

    priceLabel.text = FormatUtil.formatPrice(med.price.value)
    productImage.image = ImageUtil.loadProductImage(med.imagePath.value)

    // Update dynamic UI elements based on current stock
    updateStockDisplay(med)
    resetSpinner(med)

  /**
   * Handles the "Add to Cart" action.
   * Delegated to CartUtil to handle validation and state management.
   * Upon success, refreshes the UI to reflect the new stock level.
   */
  @FXML
  def handleAddToCart(): Unit =
    selectedMed.foreach: med =>
      CartUtil.handleAddToCart(med, qtySpinner.value.value):
        // Callback: Refresh UI after successful addition
        updateStockDisplay(med)
        resetSpinner(med)

  /**
   * Updates the stock label's text and style based on availability.
   * Uses visual cues (Green/Red) to indicate stock status.
   */
  private def updateStockDisplay(med: Medication): Unit =
    if med.stock.value > 0 then
      stockLabel.text = s"${med.stock.value} units available"
      stockLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;")
    else
      stockLabel.text = "Out of Stock"
      stockLabel.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;")

  /**
   * Resets the spinner's maximum value to match the available stock.
   * Prevents users from selecting a quantity greater than what is available.
   */
  private def resetSpinner(med: Medication): Unit =
    val max = if med.stock.value > 0 then med.stock.value else 1
    qtySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, max, 1).asInstanceOf[SpinnerValueFactory[Int]])

  /**
   * Navigates the user back to the Main Dashboard.
   */
  @FXML
  def handleBack(): Unit =
    MyApp.showMainScreen()

end ProductDetailController