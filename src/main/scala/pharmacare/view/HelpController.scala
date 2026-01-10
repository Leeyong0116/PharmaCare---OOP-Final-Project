package pharmacare.view

import javafx.fxml.FXML
import pharmacare.MyApp

class HelpController:

  @FXML
  def handleBack(): Unit =

    MyApp.showMainScreen()

end HelpController