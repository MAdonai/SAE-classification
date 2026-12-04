package vue;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Alerte extends Stage {
    public Alerte(String s) {
        setTitle("Alerte !");
        Label message = new Label(s);
        Button confirmer = new Button("OK");
        confirmer.setOnMouseClicked(e -> {
            close();
        });
        VBox scene = new VBox(message, confirmer);
        setScene(new Scene(scene));
        scene.setAlignment(Pos.CENTER);
        show();
    }
}
