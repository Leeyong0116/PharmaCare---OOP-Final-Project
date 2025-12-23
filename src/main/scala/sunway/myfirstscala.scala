package sunway

import javafx.fxml.FXMLLoader
import scalafx.Includes._
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import sunway.model.Medication
import sunway.util.Database
import sunway.view.MainScreenController 
import java.net.URL

object MyApp extends JFXApp3:

 
  var mainController: Option[MainScreenController] = None


  var rootPane: Option[scalafx.scene.layout.BorderPane] = None

  override def start(): Unit =
    
    Database.setupDB()
    if (Medication.getAllMedications.isEmpty) {
      println(" Database is empty. Seeding test data...")
      Medication("Panadol Actifast", "Painkiller", "Fast relief for headaches", 15.50, 50).save()
      Medication("Vitamin C", "Supplement", "Immune system booster", 35.00, 100).save()
      Medication("Cough Syrup", "Liquid", "For dry coughs", 12.00, 20).save()
      Medication("Face Mask", "Equipment", "3-ply surgical mask", 0.50, 200).save()
      println(" Test data inserted!")

      println("Debugging: Testing immediate retrieval...")
      val checkList = Medication.getAllMedications
      println(s"Count inside MyApp: ${checkList.length}")

      checkList.foreach { m =>
        println(s"   Found: ${m.name.value} - RM ${m.price.value}")
      }
    }
 
    val rootResource = getClass.getResource("view/RootLayout.fxml")
    val loader = new FXMLLoader(rootResource)
    val rootLayout = loader.load[javafx.scene.layout.BorderPane]() 
    
    rootPane = Option(new scalafx.scene.layout.BorderPane(rootLayout))
    
    stage = new PrimaryStage():
      title = "PharmaLink System"
      scene = new Scene(800, 600):
        root = rootPane.get

  
    showMainScreen()
  // showWelcome() /
    
  def showMainScreen(): Unit =
    val resource = getClass.getResource("view/MainScreen.fxml")
    val loader = new FXMLLoader(resource)
    
    val myInterface = loader.load[javafx.scene.Parent]()
    val controller = loader.getController[MainScreenController]()
    mainController = Option(controller) 

    rootPane.foreach(_.center = myInterface)
  
  def showWelcome(): Unit =
    val resource = getClass.getResource("view/Welcome.fxml")
    val loader = new FXMLLoader(resource)
    val welcomeInterface = loader.load[javafx.scene.Parent]()
    rootPane.foreach(_.center = welcomeInterface)

end MyApp