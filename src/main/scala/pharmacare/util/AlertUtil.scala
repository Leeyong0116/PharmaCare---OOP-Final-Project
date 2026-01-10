package pharmacare.util

import scalafx.scene.control.{Alert, TextInputDialog, ButtonType}
import scalafx.scene.control.Alert.AlertType
import pharmacare.MyApp

/**
 * Utility object for generating standard UI dialogs.
 * Centralizes the creation of error messages, information prompts, warnings,
 * and confirmation dialogs to ensure visual consistency across the application.
 */
object AlertUtil:

  /**
   * Displays a modal Error dialog.
   */
  def showError(titleStr: String, header: String, content: String): Unit =
    val alert = new Alert(AlertType.Error):
      initOwner(MyApp.stage)
      title = titleStr
      headerText = header
      contentText = content

    alert.showAndWait()

  /**
   * Displays a modal Information dialog.
   */
  def showInformation(titleStr: String, header: String, content: String): Unit =
    val alert = new Alert(AlertType.Information):
      initOwner(MyApp.stage)
      title = titleStr
      headerText = header
      contentText = content

    alert.showAndWait()

  /**
   * Displays a modal Warning dialog.
   */
  def showWarning(titleStr: String, header: String, content: String): Unit =
    val alert = new Alert(AlertType.Warning):
      initOwner(MyApp.stage)
      title = titleStr
      headerText = header
      contentText = content

    alert.showAndWait()

  /**
   * Displays a Confirmation dialog with OK/Cancel options.
   * Returns true if OK is clicked.
   */
  def showConfirmation(titleStr: String, header: String, content: String): Boolean =
    val alert = new Alert(AlertType.Confirmation):
      initOwner(MyApp.stage)
      title = titleStr
      headerText = header
      contentText = content

    val result = alert.showAndWait()

    result match
      case Some(ButtonType.OK) => true
      case _ => false

  /**
   * Displays a text input dialog.
   */
  def showInput(titleStr: String, header: String, content: String): Option[String] =
    val dialog = new TextInputDialog():
      initOwner(MyApp.stage)
      title = titleStr
      headerText = header
      contentText = content

    dialog.showAndWait()

end AlertUtil