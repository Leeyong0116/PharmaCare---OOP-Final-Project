package pharmacare.util

import scalafx.scene.control.{Alert, TextInputDialog, ButtonType}
import scalafx.scene.control.Alert.AlertType
import pharmacare.MyApp

object AlertUtil {

  // display an error dialog
  def showError(titleStr: String, header: String, content: String): Unit = {
    new Alert(AlertType.Error) {
      initOwner(MyApp.stage)
      title = titleStr
      headerText = header
      contentText = content
    }.showAndWait()
  }

  // display an information dialog
  def showInformation(titleStr: String, header: String, content: String): Unit = {
    new Alert(AlertType.Information) {
      initOwner(MyApp.stage)
      title = titleStr
      headerText = header
      contentText = content
    }.showAndWait()
  }

  // display a warning dialog
  def showWarning(titleStr: String, header: String, content: String): Unit = {
    new Alert(AlertType.Warning) {
      initOwner(MyApp.stage)
      title = titleStr
      headerText = header
      contentText = content
    }.showAndWait()
  }

  // display a confirmation dialog and return true if user clicks OK
  def showConfirmation(titleStr: String, header: String, content: String): Boolean = {
    val alert = new Alert(AlertType.Confirmation) {
      initOwner(MyApp.stage)
      title = titleStr
      headerText = header
      contentText = content
    }
    val result = alert.showAndWait()
    result match {
      case Some(ButtonType.OK) => true
      case _ => false
    }
  }

  def showInput(titleStr: String, header: String, content: String): Option[String] = {
    val dialog = new TextInputDialog() {
      initOwner(MyApp.stage)
      title = titleStr
      headerText = header
      contentText = content
    }
    dialog.showAndWait()
  }
}