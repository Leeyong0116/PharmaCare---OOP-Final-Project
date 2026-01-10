package pharmacare.model

import scalafx.beans.property.{StringProperty, DoubleProperty, IntegerProperty}
import scalikejdbc.*
import pharmacare.util.Database

/**
 * Model class representing a pharmaceutical product within the inventory.
 * Utilizes **ScalaFX Properties** to implement the Observer Pattern, allowing
 * UI components (such as TableViews or labels) to automatically update when
 * the underlying data changes (e.g., stock decrement).
 *
 * @param nameS Initial name of the medication.
 * @param brandS Initial brand/manufacturer.
 * @param formS Initial physical form (Tablet, Liquid, etc.).
 * @param categoryS Initial therapeutic category.
 * @param symptomsS Initial target symptoms.
 * @param descriptionS Initial detailed description.
 * @param priceD Initial unit price.
 * @param stockI Initial stock quantity.
 * @param imagePathS Initial file path to the product image.
 */
class Medication(
                  nameS: String,
                  brandS: String,
                  formS: String,
                  categoryS: String,
                  symptomsS: String,
                  descriptionS: String,
                  priceD: Double,
                  stockI: Int,
                  imagePathS: String
                ):

  // Reactive properties bound to the View layer
  var name = StringProperty(nameS)
  var brand = StringProperty(brandS)
  var form = StringProperty(formS)
  var category = StringProperty(categoryS)
  var symptoms = StringProperty(symptomsS)
  var description = StringProperty(descriptionS)
  var price = DoubleProperty(priceD)
  var stock = IntegerProperty(stockI)
  var imagePath = StringProperty(imagePathS)

  /**
   * Alias property for the medication category.
   * Provides a semantic abstraction for UI binding contexts.
   */
  def medType: StringProperty = category

end Medication

/**
 * Companion object for the Medication class.
 * Acts as a **Factory** to instantiate Medication objects from raw database result sets.
 * This separation ensures clean mapping logic between the Data Access Layer (DAO) and the Model.
 */
object Medication extends Database:

  /**
   * Factory method to construct a Medication instance from a SQL ResultSet.
   * Maps database column names to the class constructor parameters.
   *
   * @param rs The wrapped JDBC ResultSet containing the row data.
   * @return A new instance of Medication populated with database values.
   */
  def fromResultSet(rs: WrappedResultSet): Medication =
    new Medication(
      rs.string("name"),
      rs.string("brand"),
      rs.string("form"),
      rs.string("category"),
      rs.string("symptoms"),
      rs.string("description"),
      rs.double("price"),
      rs.int("stock"),
      rs.string("image_path")
    )

end Medication