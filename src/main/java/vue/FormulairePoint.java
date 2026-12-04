package vue;

import controller.Controller;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modele.Donnee;
import modele.EnsembleDonnees;
import modele.Valeur;
import modele.exceptions.ExceptionNothingSelectedOnListView;

import java.util.*;

// TODO : faire en sorte que à la place de mettre une valeur numérique pour certains champs dont on attend une valeur ordinale on puisse sélectionner
//  avec un listview pour que ça soit plus intuitif et moins bizarre

public class FormulairePoint extends Stage {
    private final Controller controller;
    private List<String> champs;
    private final List<Node> saisies = new ArrayList<>();
    private final GridPane grille;
    private Map<String, Node> elements;
    private Map<String, Map<String, Double>> valeursNonNumeriques;
    private List<String> champsIgnores = new ArrayList<>();

    public FormulairePoint(Controller controller, EnsembleDonnees ed) {
        this.controller = controller;
        setTitle("Ajouter un point");
        initModality(Modality.APPLICATION_MODAL);
        grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);
        grille.setPadding(new Insets(15));
        // Bouton
        Button boutonValider = new Button("Valider");
        boutonValider.setDefaultButton(true);
        boutonValider.setOnAction(e -> valider());

        Button annuler = new Button("Annuler");
        annuler.setCancelButton(true);
        annuler.setOnAction(e -> close());
        // VBOX pour l'affichage
        VBox scene = new VBox(grille, boutonValider, annuler);
        setScene(new Scene(scene));
        champs = ed.getChamps();
        saisies.clear();
        grille.getChildren().clear();
        valeursNonNumeriques = ed.getValeursNonNumeriques();
        elements = new HashMap<>();
        for (int i = 0; i < champs.size(); i++) {
            String champ = champs.get(i);
            Map<String, Double> valeursPossibles = valeursNonNumeriques.get(champ);

            if (valeursPossibles != null) {
                // ordinal -> ListView
                ListView<String> lv = new ListView<>(
                        FXCollections.observableArrayList(valeursPossibles.keySet()));
                lv.setOrientation(Orientation.HORIZONTAL);
                lv.setPrefHeight(50);
                saisies.add(lv);
                grille.add(new Label(champ), 0, i);
                grille.add(lv, 1, i);
                elements.put(champ, lv);
            } else {
                // numérique ou ignoré -> TextField
                TextField tf = new TextField();
                saisies.add(tf);
                grille.add(new Label(champ), 0, i);
                grille.add(tf, 1, i);
                elements.put(champ, tf);
                if (ed.getDonnee(0).getValeur(champ).isIgnore()) {
                    champsIgnores.add(champ);
                }
            }
        }
        show();
    }

    private void valider() {
        Map<String, Double> num = new HashMap<>();
        Map<String, String> reelles = new HashMap<>();
        Map<String, Valeur> mv = new HashMap<>();
        try {
            for (Map.Entry<String, Node> entry : elements.entrySet()) {
                if (entry.getValue() instanceof TextField tf) {
                    if (champsIgnores.contains(entry.getKey())) {
                        mv.put(entry.getKey(), new Valeur(tf.getText().trim()));
                    } else {
                        mv.put(entry.getKey(),
                                new Valeur(Double.parseDouble(tf.getText().trim().replace(',', '.'))));
                    }
                }
                else if(entry.getValue() instanceof ListView<?> lv && lv.getItems().getFirst() instanceof String){
                    if(lv.getSelectionModel().getSelectedItem() == null) throw new ExceptionNothingSelectedOnListView("Vous devez sélectionner une proposition pour chaque entrée");
                    String selectionne = (String)lv.getSelectionModel().getSelectedItem();
                    System.out.println("lv sélectionné : "+ selectionne);
                    mv.put(entry.getKey(), new Valeur(valeursNonNumeriques.get(entry.getKey()).get(selectionne), selectionne));
                }
            }
        } catch (NumberFormatException ex) {
            new Alerte("Chaque champ doit contenir un nombre.");
            return;
        } catch(ExceptionNothingSelectedOnListView e) {
            new Alerte(e.getMessage());
            return;
        }
        controller.ajouterDonneeSansCategorie(new Donnee(mv, ""));
        close();
    }
}