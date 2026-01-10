package pharmacare.dao

trait BaseDAO[T]:

  def getAll(): List[T]

  def save(item: T): Unit

  def delete(id: String): Unit

end BaseDAO