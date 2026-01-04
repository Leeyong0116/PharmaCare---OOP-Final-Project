package pharmacare.model


case class User(
                 username: String,
                 password: String,
                 role: String,
                 address: String = "",
                 state: String = "Selangor",
                 age: Int = 0,
                 gender: String = "N/A"
               ) {
  def isAdmin: Boolean = role == "ADMIN"
}