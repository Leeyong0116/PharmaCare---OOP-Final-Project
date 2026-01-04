package pharmacare.util

import scalafx.scene.image.Image

object ImageUtil {

  val DefaultImagePath = "/pharmacare/Images/products/default.png"


  def loadProductImage(imageName: String, width: Double = 200, height: Double = 200): Image = {
    val imgPath = s"/pharmacare/Images/products/$imageName"
    try {

      if (getClass.getResource(imgPath) != null) {
        new Image(getClass.getResource(imgPath).toExternalForm, width, height, true, true, true)
      } else {

        new Image(getClass.getResource(DefaultImagePath).toExternalForm, width, height, true, true, true)
      }
    } catch {
      case _: Exception =>
        new Image(getClass.getResource(DefaultImagePath).toExternalForm, width, height, true, true, true)
    }
  }
}