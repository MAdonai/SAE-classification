package vue;

import controller.Controller;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormulaireAlgoKnn extends Stage {
    private ToggleGroup tgMethodeDistance;
    private CheckBox cbNormalise;
    private Button boutonConfirmer;
    public FormulaireAlgoKnn(Controller c) {
        setTitle("Paramètres de KNN");
        TilePane tp = new TilePane();
        // création du formulaire avec radio button
        Label choixDistance = new Label("choisissez la formule de la distance");

        tgMethodeDistance = new ToggleGroup();
        RadioButton manhattan = new RadioButton("Manhattan");
        RadioButton euclidienne = new RadioButton("Euclidienne");
        manhattan.setToggleGroup(tgMethodeDistance);
        euclidienne.setToggleGroup(tgMethodeDistance);
        tgMethodeDistance.getToggles().get(0).setSelected(true);
        cbNormalise = new CheckBox("Normalisé");

        Slider slider = new Slider(3, 15, 3);
        slider.setOrientation(Orientation.HORIZONTAL);
        slider.setMajorTickUnit(2);
        slider.setMinorTickCount(0);
        slider.setSnapToTicks(true);
        slider.setShowTickMarks(true);
        slider.setShowTickLabels(true);
        slider.setBlockIncrement(2);

        Label valeurDuSlider = new Label();
        slider.valueProperty().addListener(e -> {
            valeurDuSlider.setText(String.valueOf((int)slider.getValue()));
        });

        boutonConfirmer = new Button("confirmer la classification");
        boutonConfirmer.setOnMouseClicked(e -> {
            String formule;
            if(tgMethodeDistance.getSelectedToggle().equals(tgMethodeDistance.getToggles().get(0))) {
                formule = "Manhattan";
            }
            else {
                formule = "Euclidienne";
            }


            c.classifierDonnees(formule, cbNormalise.isSelected(), (int)slider.getValue());
        });
        tp.getChildren().addAll(
          choixDistance,
          manhattan,
          euclidienne,
          cbNormalise
        );
        tp.setOrientation(Orientation.VERTICAL);
        VBox scene = new VBox(
                tp,
                slider,
                valeurDuSlider,
                boutonConfirmer
        );
        setScene(new Scene(scene));
        show();
    }
}
