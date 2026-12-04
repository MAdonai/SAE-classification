package vue;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
/*
TODO: créer le texte pour la fenêtre d'aide
 */
public class FenetreAide extends Stage {
    public FenetreAide(){
        setTitle("Aide");
        StringBuilder sb = new StringBuilder();
        sb.append("Explication des boutons :\n")
                .append("\t-Le bouton \"charger fichier\" permet de charger un fichier sous le format csv, ")
                .append("vous devez charger un fichier qui contient les données et non un fichier qui contient la description des données ")
                .append("se terminant par \"-desc.csv\".\n\n")
                .append("\t-Le bouton \"ajouter fenêtre\" permet de dupliquer la fenêtre pour vous permettre d'avoir ")
                .append("plusieurs angles de vue sur le nuage de point.\n\n")
                .append("\t-Le bouton \"ajouter un point\" vous permet d'ouvrir un formulaire et de remplir les champs pour ajouter un ")
                .append("point qui sera visible sur votre nuage de points avec pour forme un X.\n\n")
                .append("\t-Le bouton \"Classifier les données\" permet d'ouvrir le formulaire de classification pour classifier les points")
                .append("que vous avez ajouté. Ils auront désormais une catégorie et garderont la forme \"X\" pour les différencier des points qui étaient là à l'origine.");
        Label texte = new Label(sb.toString());
        texte.setWrapText(true);
        VBox scene = new VBox(texte);
        setScene(new Scene(scene));
        show();
    }




}
