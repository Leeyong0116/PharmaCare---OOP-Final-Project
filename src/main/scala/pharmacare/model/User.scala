package pharmacare.model

import scalafx.beans.property.{StringProperty, IntegerProperty, ObjectProperty}


abstract class User(nameS: String, passwordS: String):
  val username = StringProperty(nameS)
  val password = StringProperty(passwordS)


  def roleName: String
  def isAdmin: Boolean

class Admin(nameS: String, passwordS: String) extends User(nameS, passwordS):
  override def roleName: String = "Administrator"
  override def isAdmin: Boolean = true

class Customer(
                nameS: String,
                passwordS: String,
                addressS: String,
                stateS: String,
                ageI: Int,
                genderS: String
              ) extends User(nameS, passwordS):

  val address = StringProperty(addressS)
  val state = StringProperty(stateS)
  val age = IntegerProperty(ageI)
  val gender = StringProperty(genderS)

  override def roleName: String = "Customer"
  override def isAdmin: Boolean = false