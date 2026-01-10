package pharmacare.util

import scalafx.scene.image.Image

/**
 * Utility object for handling image resource loading.
 * Provides fault-tolerant methods to load product images, falling back to a default placeholder
 * if the specific image file is missing or corrupted.
 */
object ImageUtil:

  // Path to the fallback image used when a requested resource is unavailable
  val DefaultImagePath = "/pharmacare/Images/products/default.png"

  /**
   * Loads a product image from the classpath resources.
   * If the specified image cannot be found, the default placeholder image is returned instead.
   *
   * @param imageName The filename of the image (e.g., "panadol.png").
   * @param width The desired width for scaling (default: 200).
   * @param height The desired height for scaling (default: 200).
   * @return A ScalaFX Image object ready for display.
   */
  def loadProductImage(imageName: String, width: Double = 200, height: Double = 200): Image =
    val imgPath = s"/pharmacare/Images/products/$imageName"

    try
      // Check if resource exists before attempting to load
      if getClass.getResource(imgPath) != null then
        new Image(getClass.getResource(imgPath).toExternalForm, width, height, true, true, true)
      else
        // Fallback if specific file is missing
        println(s"Warning: Image not found '$imgPath', using default.")
        new Image(getClass.getResource(DefaultImagePath).toExternalForm, width, height, true, true, true)
    catch
      case _: Exception =>
        // Safety net: Return default image on any IO exception or URL error
        new Image(getClass.getResource(DefaultImagePath).toExternalForm, width, height, true, true, true)

end ImageUtil