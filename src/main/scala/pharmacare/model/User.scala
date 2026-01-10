package pharmacare.model

import scalafx.beans.property.{StringProperty, IntegerProperty, ObjectProperty}

/**
 * Abstract base class representing a generic user in the system.
 * Implements the **Inheritance** principle, allowing specific user types (Admin, Customer)
 * to share common attributes (username, password) while defining their own specific behaviors.
 *
 * @param nameS The initial username.
 * @param passwordS The initial password.
 */
abstract class User(nameS: String, passwordS: String):

  // ScalaFX Properties allow for real-time data binding with UI components
  val username = StringProperty(nameS)
  val password = StringProperty(passwordS)

  /**
   * Abstract method to retrieve the display name of the user's role.
   * Demonstrates **Polymorphism**, as subclasses provide specific implementations.
   */
  def roleName: String

  /**
   * Abstract method to check administrative privileges.
   * Useful for access control logic in the view layer.
   */
  def isAdmin: Boolean

end User

/**
 * Concrete class representing an Administrator.
 * Inherits from User and overrides abstract methods to define administrative privileges.
 */
class Admin(nameS: String, passwordS: String) extends User(nameS, passwordS):

  override def roleName: String = "Administrator"

  override def isAdmin: Boolean = true

end Admin

/**
 * Concrete class representing a Customer.
 * Extends the base User class by adding domain-specific fields required for 
 * order processing, such as shipping address and demographics.
 */
class Customer(
                nameS: String,
                passwordS: String,
                addressS: String,
                stateS: String,
                ageI: Int,
                genderS: String
              ) extends User(nameS, passwordS):

  // Customer-specific properties bound to the Profile UI
  val address = StringProperty(addressS)
  val state = StringProperty(stateS)
  val age = IntegerProperty(ageI)
  val gender = StringProperty(genderS)

  override def roleName: String = "Customer"

  override def isAdmin: Boolean = false

end Customer