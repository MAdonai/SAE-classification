import controller.Controller;
import javafx.application.Application;
import javafx.stage.Stage;
import modele.EnsembleDonnees;
import vue.Vue2D;

public class App extends Application {

    public static void main(String[] args) {
        launch(args);
    }
    @Override
    public void start(Stage stage) throws Exception {
        EnsembleDonnees ed = new EnsembleDonnees();
        Controller c = new Controller(ed);
        Vue2D vue = new Vue2D(c, ed);
        ed.addObserver(vue);
    }
}
