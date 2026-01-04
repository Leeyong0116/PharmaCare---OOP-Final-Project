package pharmacare.model

case class User(username: String, password: String, role: String) {
  def isAdmin: Boolean = role == "ADMIN"
}