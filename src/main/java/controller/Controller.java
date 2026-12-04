package controller;

import modele.Donnee;
import modele.EnsembleDonnees;
import modele.UpdateReason;
import vue.Vue2D;

import java.io.File;

public class Controller {
    private final EnsembleDonnees ed;

    /**
     * Crée une instance de Controller
     * @param ed
     */
    public Controller(EnsembleDonnees ed) {
        this.ed = ed;
    }

    /**
     * Charge un fichier csv, qui correspond à un ensemble de données
     * @param f
     */
    public void chargerEnsembleDonnees(File f) {
        this.ed.chargerCSV(f);
    }

    /**
     * Ajoute une donnee qui contient une chaine nulle comme catégorie
     *  @param d
     **/
    public void ajouterDonneeSansCategorie(Donnee d) {
        d.setCategorie("");
        this.ed.ajouterDonnee(d);
    }

    /**
     * appelle la methode classifierDonnees de EnsembleDonnee, qui classe les donnees non classées
     */
    public void classifierDonnees(String s, boolean normalise, int nbVoisins) {
        this.ed.classifierDonnees(s, normalise, nbVoisins);
    }

    /**
     * Ajoute une nouvelle vue au controller, et notifie les donnees du changement, avec notifyObservers (et les update)
     * @param ed
     */
    public void ajouterVue(EnsembleDonnees ed) {
        Vue2D nouvelleVue = new Vue2D(this, ed);
        ed.addObserver(nouvelleVue);
        ed.notifyObservers(UpdateReason.NEWWINDOW);
    }
    /*
    TODO : faire en sorte que quand le formulaire de l'algo KNN a été validé dans la classe FormulaireAlgoKnn, les réglages soient enregistrés
     */
//    public void parametrerKnn(String s, boolean normalise, int nbVoisins) {
//        classifierDonnees(s, normalise, nbVoisins);
//    }
}
