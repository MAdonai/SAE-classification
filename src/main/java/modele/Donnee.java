package modele;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Donnee {
    private Map<String, Valeur> mapValeurs;
    private Boolean donneeOrigine;
    private String categorie;

    /**
     * Constructeur de Donnee lorsqu'on ne connaît pas la catégorie
     * @param ld liste de double qui correspond à une ligne du fichier CSV
     * @param ch liste de String qui correspond au champ associé à chaque valeur
     */
    public Donnee(List<Double> ld, List<String> ch) {
        mapValeurs = new HashMap<>();
        for(int i = 0; i<ld.size(); i++) {
            mapValeurs.put(ch.get(i), new Valeur(ld.get(i)));
        }
        this.categorie = "";
        donneeOrigine = false;
    }

    /**
     * Constructeur de Donnee lorsqu'on connaît déjà la catégorie
     * @param ld liste de double sur la ligne du fichier CSV
     * @param ch les champs associés (tout en haut du CSV)
     * @param cat la catégorie en String
     */
    public Donnee(List<Double> ld, List<String> ch, String cat) {
        this(ld, ch);
        this.categorie = cat;
        donneeOrigine = true;
    }

    /**
     * Constructeur de Donnee pour le jalon 2 qui prend en compte les valeurs réelles et la correspondance en valeurs numérique
     * @param num liste des valeurs de la ligne dans le csv, sans la catégorie
     * @param reelles liste des noms de colonnes
     * @param cat la catégorie de la donnée en string
     */
    public Donnee(Map<String, Double> num, Map<String, String> reelles, String cat) {
        mapValeurs = new HashMap<>();
        for(Map.Entry<String, Double> entry : num.entrySet()) {
            mapValeurs.put(entry.getKey(), new Valeur(entry.getValue(), reelles.get(entry.getKey())));
        }
        categorie = cat;
        donneeOrigine = cat != null;
    }
    public Donnee(Map<String, Valeur> mv, String cat) {
        mapValeurs = mv;
        categorie = cat;
        if(categorie==null)
            categorie="";
    }

    /**
     * méthode qui retourne la valeur associée à une colonne dans le CSV.
     * @param s : la valeur du champ en chaîne de caractère
     * @return la valeur associée
     */
    public Valeur getValeur(String s) {
        return mapValeurs.get(s);
    }
//    public String getValeurReelle(String s) { return valeursReelles.get(s); }
//    public Map<String, String> getValeursReelles() {return valeursReelles;}
    /**
     * retourne la catégorie associée à cette donnée
     * @return String de la catégorie
     */
    public String getCategorie() {
        return this.categorie;
    }

    /**
     * change la catégorie de la donnée, par exemple pour les données non catégorisées.
     * @param newCat : chaîne de caractère qui devient la catégorie
     */
    public void setCategorie(String newCat) {
        this.categorie = newCat;
    }
    public boolean getOriginaire() {
        return donneeOrigine;
    }
    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        for(Map.Entry<String, Valeur> valeur : mapValeurs.entrySet()) {
            s.append(valeur.getKey()).append(" : ");
            s.append(valeur.getValue().toString()).append('\n');
        }
        if (categorie.equals("")) {
            s.append("catégorie : (non classée)");
        } else {
            s.append("catégorie : ").append(categorie);
        }

        return s.toString();
    }
}
