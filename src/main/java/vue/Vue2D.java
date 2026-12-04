package vue;

import controller.Controller;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;
import modele.Donnee;
import modele.EnsembleDonnees;
import modele.Valeur;

import java.io.File;
import java.util.*;

/*
TODO: faire en sorte que le formulaire d'ajout d'un point puisse afficher les valeurs non numériques pour les champs concernés au lieu de
 demander une valeur numérique. (Très important)
TODO: afficher du texte sur l'axe correspondant quand on a affaire à une valeur non numérique
TODO: au lieu d'afficher la correspondance de la valeur sur l'axe quand c'est ordinal on peut faire une infobulle pour que au survol de la
 souris ça affiche toutes les données du point **fait**
 */
public class Vue2D extends Stage implements DonneesObserver {
    private Controller controller;

    // ListView qui est une liste des axes pour la projection
    private List<ListView<String>> selecteurDAxes;
    private String axeX;
    private String axeY;
    protected ScatterChart<Number, Number> nuage;
    private Button formulairePoint;
    private Button dupliquerVue;
    private Button boutonClassifier;
    private List<Donnee> points;
    private List<Donnee> pointsAjoutes;
    private Map<String, Double> correspondanceX = new LinkedHashMap<>();
    private Map<String, Double> correspondanceY = new LinkedHashMap<>();
    public Vue2D(Controller c, EnsembleDonnees ed) {
        controller = c;

        // création du nuage de points
        nuage = createNuage();
        // création du sélecteur des axes
        selecteurDAxes = creerSelecteurAxes();
        HBox boiteDeSelecteurs = new HBox();
        boiteDeSelecteurs.getChildren().addAll(selecteurDAxes);
        // bouton qui duplique la vue
        dupliquerVue = new Button("ajouter fenêtre");
        dupliquerVue.setOnAction(e -> {
            c.ajouterVue(ed);
        });

        // fonction pour ajout d'un point
        formulairePoint = new Button("ajouter un point");
        formulairePoint.setOnAction(e -> {
            if(points == null || points.isEmpty()) new Alerte("Vous n'avez pas encore chargé de données, chargez un jeu de données avant d'ajouter un point.");
            else new FormulairePoint(controller, ed);
        });
        boutonClassifier = new Button("classifier les données");
        boutonClassifier.setOnAction(e -> {
            if(pointsAjoutes == null || pointsAjoutes.isEmpty()) new Alerte("Il n'y a rien à classifier!!");
            else new FormulaireAlgoKnn(controller);
        });
        VBox nuageEtSelecteurs = new VBox(
                nuage, boiteDeSelecteurs
        );
        VBox boutons = new VBox(
                creerBoutonAide(),
                createChargeurDeFichier(),
                dupliquerVue,
                formulairePoint,
                boutonClassifier
        );
        HBox scene = new HBox(
                nuageEtSelecteurs,
                boutons
        );
        scene.getStylesheets().add("scatterchart-styles.css");
        scene.getStylesheets().add("button-styles.css");
        setScene(new Scene(scene));
        setTitle("Nuage de points");
        show();
        setOnCloseRequest(e -> {
            if(Window.getWindows().stream().filter(w -> w instanceof Vue2D).count() <= 1)
                Platform.exit();
        });
    }
    private Button createChargeurDeFichier() {
        Button chargeurFichier = new Button("charger fichier");
        chargeurFichier.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setInitialDirectory(new File("src/main/resources/"));
            fileChooser.setTitle("sélectionner un fichier CSV");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv"));
            File selectedFile = fileChooser.showOpenDialog(this);
            if(selectedFile == null) return;
            controller.chargerEnsembleDonnees(selectedFile);
        });
        return chargeurFichier;
    }
    private ScatterChart<Number, Number> createNuage() {
        NumberAxis xAxis = new NumberAxis();
        xAxis.setForceZeroInRange(false);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setForceZeroInRange(false);
        ScatterChart<Number, Number> n = new ScatterChart<>(xAxis, yAxis);
        return n;
    }
    private List<ListView<String>> creerSelecteurAxes() {
        List<ListView<String>> lv = new ArrayList<>();
        ListView<String> lvX = new ListView<>();
        lvX.setOnMouseClicked(e -> {
            axeX = lvX.getSelectionModel().getSelectedItem();
            if(axeX == null) return;
            modifierAxes();
        });
        ListView<String> lvY = new ListView<>();
        lvY.setOnMouseClicked(e -> {
            axeY = lvY.getSelectionModel().getSelectedItem();
            if(axeY == null) return;
            modifierAxes();
        });
        lvX.setMaxHeight(200);
        lvY.setMaxHeight(200);
        lv.add(lvX);
        lv.add(lvY);
        return lv;
    }
    private Map<String, Double> construireCorrespondance(String axe) {
        List<Donnee> tous = new ArrayList<>(points);
        tous.addAll(pointsAjoutes);

        Map<String, Double> corr = new LinkedHashMap<>();
        Set<String> textesIgnores = new TreeSet<>();

        for (Donnee d : tous) {
            Valeur v = d.getValeur(axe);
            if (v.isIgnore()) {
                textesIgnores.add(v.getTexte());
            } else if (!v.getTexte().isEmpty()) {
                corr.putIfAbsent(v.getTexte(), v.getDouble());
            }
        }
        double i = 1;
        for (String t : textesIgnores) {
            corr.put(t, i++);
        }
        return corr;
    }
    private double position(Donnee d, String axe, Map<String, Double> corr) {
        Valeur v = d.getValeur(axe);
        if (v.isIgnore()) return corr.get(v.getTexte());
        return v.getDouble();
    }
    private void configurerAxe(NumberAxis axe, Map<String, Double> corr) {
        if (corr.isEmpty()) {
            axe.setAutoRanging(true);
            axe.setMinorTickCount(5);
            axe.setTickLabelRotation(0);
            axe.setTickLabelFormatter(new NumberAxis.DefaultFormatter(axe));
            return;
        }
        double pas = Collections.min(corr.values());
        double max = Collections.max(corr.values());

        axe.setAutoRanging(false);
        axe.setLowerBound(0);
        axe.setUpperBound(max + pas);
        axe.setTickUnit(pas);
        axe.setMinorTickCount(0);
        axe.setTickLabelRotation(45);
        axe.setTickLabelFormatter(new StringConverter<Number>() {
            @Override
            public String toString(Number n) {
                for (Map.Entry<String, Double> e : corr.entrySet()) {
                    if (Math.abs(e.getValue() - n.doubleValue()) < 1e-6) return e.getKey();
                }
                return "";
            }
            @Override
            public Number fromString(String s) {
                return corr.getOrDefault(s, 0.0);
            }
        });
    }
    public void modifierAxes() {
        nuage.getData().clear();
        nuage.getData().remove(0, nuage.getData().size());
        List<String> categories = new ArrayList<>();
        for(Donnee d : points) {
            if(!categories.contains(d.getCategorie())) {
                categories.add(d.getCategorie());
            }
        }
        if(!pointsAjoutes.isEmpty()) {
            for(Donnee d : pointsAjoutes) {
                if(d.getCategorie().isEmpty())
                    categories.add("");
            }

        }
        remplirNuage(categories);
    }

    /**
     * permet de remplir une série associée à une catégorie
     * @param categ
     */
    protected void remplirSerie(String categ) {
        List<XYChart.Data<Number, Number>> serieDePoints = new ArrayList<>();
        for(Donnee d : points) {
            if(d.getCategorie().equals(categ)) {
                XYChart.Data<Number, Number> p = new XYChart.Data<>(
                        position(d, axeX, correspondanceX),
                        position(d, axeY, correspondanceY));
                serieDePoints.add(p);
                StackPane visuel = new StackPane();
                Tooltip bulle = new Tooltip(d.toString());
                visuel.getStyleClass().add("chart-symbol");

                visuel.setOnMouseEntered(e -> bulle.show(visuel, e.getScreenX() + 10, e.getScreenY() + 10));
                visuel.setOnMouseExited(e -> bulle.hide());
                p.setNode(visuel);
            }
        }
        for(Donnee d : pointsAjoutes) {
            if(d.getCategorie().equals(categ)) {
                XYChart.Data<Number, Number> p = new XYChart.Data<>(
                        position(d, axeX, correspondanceX),
                        position(d, axeY, correspondanceY));
                serieDePoints.add(p);
                StackPane symbole = new StackPane();
                Tooltip bulle = new Tooltip(d.toString());

                symbole.setOnMouseEntered(e -> bulle.show(symbole, e.getScreenX() + 10, e.getScreenY() + 10));
                symbole.setOnMouseExited(e -> bulle.hide());

                symbole.setStyle(
                        "-fx-shape: \"M2,0 L5,4 L8,0 L10,0 L10,2 L6,5 L10,8 L10,10 L8,10 L5,6 L2,10 L0,10 L0,8 L4,5 L0,2 L0,0 Z\";" +
                                "-fx-padding: 4px;"
                );
                p.setNode(symbole);
            }
        }
        XYChart.Series<Number, Number> nouvelleSerie = new XYChart.Series<>();
        nouvelleSerie.getData().setAll(serieDePoints);

        nuage.getData().add(nouvelleSerie);
        if(categ.isEmpty()) {
            nouvelleSerie.setName("donnée sans catégorie");
        }
        else nouvelleSerie.setName(categ);
    }

    /**
     * permet de remplir le nuage de points
     * @param categories
     */
    private void remplirNuage(List<String> categories) {
        if (axeX == null || axeY == null) return;

        nuage.getData().clear();
        nuage.getXAxis().setLabel(axeX);
        nuage.getYAxis().setLabel(axeY);

        correspondanceX = construireCorrespondance(axeX);
        correspondanceY = construireCorrespondance(axeY);
        configurerAxe((NumberAxis) nuage.getXAxis(), correspondanceX);
        configurerAxe((NumberAxis) nuage.getYAxis(), correspondanceY);

        for (String s : categories) {
            remplirSerie(s);
        }
    }
    private Button creerBoutonAide() {
        Button boutonAide = new Button("?");
        boutonAide.getStyleClass().add("bouton-aide");
        boutonAide.setOnAction(e -> new FenetreAide());
        return boutonAide;
    }

    @Override
    public void updateNuage(EnsembleDonnees ed) {
        points = ed.getDonnees();
        pointsAjoutes = ed.getDonneesAjoutees();
        List<String> categories = ed.getCategories();
        remplirNuage(categories);
    }

    @Override
    public void updateNouvelEnsemble(EnsembleDonnees ed) {
        ObservableList<String> axes = FXCollections.observableArrayList(ed.getChamps());
        ListView<String> lvX = selecteurDAxes.get(0);
        ListView<String> lvY = selecteurDAxes.get(1);
        lvX.setItems(axes);

        lvY.setItems(axes);
        axeX = ed.getChamps().get(0);
        lvX.getSelectionModel().select(0);
        axeY = ed.getChamps().get(1);
        lvY.getSelectionModel().select(1);
        updateNuage(ed);
    }
    @Override
    public void updateNewWindow(EnsembleDonnees ed) {
        if(ed.getChamps().isEmpty()) return;
        updateNouvelEnsemble(ed);
    }
}
