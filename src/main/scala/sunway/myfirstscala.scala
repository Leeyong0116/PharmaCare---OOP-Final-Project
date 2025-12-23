package sunway

import javafx.fxml.FXMLLoader
import scalafx.Includes.*
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import sunway.MyApp.{getClass, stage}
import sunway.util.Database
import java.net.URL

object MyApp extends JFXApp3:

  Database.setupDB()

  var rootPane: Option[scalafx.scene.layout.BorderPane] = None
  val rootLayoutResource: URL = getClass.getResource("view/RootLayout.fxml")

  var mainController: Option[sunway.view.MainScreenController] = None
  override def start(): Unit =
    val loader = new FXMLLoader(rootLayoutResource)
    loader.load()
    rootPane = Option(loader.getRoot[javafx.scene.layout.BorderPane]())
    var borderPaneController = loader.getController[sunway.view.RootLayoutController]

    stage = new PrimaryStage():
      title = "Pharmacy System"
      scene = new Scene(800, 600):
        root = rootPane.get

    showWelcome() // call the method to show welcome screen

  // can create a parametric method to reuse the show welcome method
  def showWelcome(): Unit =
    val res = getClass.getResource("view/Welcome.fxml")
    val loader = new FXMLLoader(res)
    loader.load()
    rootPane.foreach(_.center = loader.getRoot[javafx.scene.Parent]())

  def showMainScreen(): Unit =
    val res = getClass.getResource("view/MainScreen.fxml")
    val loader = new FXMLLoader(res)
    loader.load()
    rootPane.foreach(_.center = loader.getRoot[javafx.scene.Parent]())


end MyApp
