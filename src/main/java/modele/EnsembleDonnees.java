package modele;

import modele.exceptions.ExceptionDescriptionFileSelected;
import vue.Alerte;
import vue.DonneesObserver;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.*;

public class EnsembleDonnees {
    private List<String> champs;
    private List<String> categories;
    protected List<DonneesObserver> observers;
    private List<Donnee> donnees;
    private List<Donnee> nouvellesDonnees;
    private Map<String, Map<String, Double>> valeursNonNumeriques;

    /**
     * Constructeur de EnsembleDonnees, il initialise juste les attributs.
     */
    public EnsembleDonnees() {
        champs = new ArrayList<>();
        categories = new ArrayList<>();
        observers = new ArrayList<>();
        donnees = new ArrayList<>();
        nouvellesDonnees = new ArrayList<>();
        valeursNonNumeriques = new HashMap<>();
    }

    /**
     * Notifie les observateurs du modèle, notamment la vue
     */
    public void notifyObservers(UpdateReason reason) {
        switch (reason) {
            case NEWSET : {
                for(DonneesObserver observer : observers) {
                    observer.updateNouvelEnsemble(this);
                }
                break;
            }
            case DATACHANGES: {
                for(DonneesObserver observer : observers) {
                    observer.updateNuage(this);
                }
                break;
            }
            case NEWWINDOW: {
                observers.getLast().updateNewWindow(this);
                break;
            }
        }

    }

    /**
     * Ajoute un observateur qui sera notifié à chaque fois plus tard
     * @param o DonneesObserver qui est une classe qui implémente cette interface
     */
    public void addObserver(DonneesObserver o) {
        if(!observers.contains(o))
            observers.add(o);
    }

    /**
     * Ajoute une catégorie à la liste des catégories
     * @param cat String de la catégorie
     */
    public void ajoutCategorie(String cat){
        this.categories.add(cat);
    }

    /**
     * Retourne tous les champs de l'ensemble de données, à l'en-tête du CSV.
     * @return la liste de String qui représente chaque champ sauf le champ catégorie.
     */
    public List<String> getChamps() {
        return new ArrayList<>(champs);
    }

    /**
     * Initialise les champs.
     * @param ch liste des champs en String
     */
    public void setChamps(List<String> ch) {
        for(String s : ch) {
            champs.add(s);
        }
    }

    /**
     * retourne la donnée à l'index i
     * @param i l'indexe
     * @return la Donnee à l'indexe i
     */
    public Donnee getDonnee(int i) {
        return this.donnees.get(i);
    }

    /**
     * retourne toute la liste des categories
     * @return String des categories
     */
    public List<String> getCategories() { return new ArrayList<>(categories);}

    /**
     * retourne la liste de toutes les données de l'ensemble.
     * @return liste de Donnee.
     */
    public List<Donnee> getDonnees() { return this.donnees; }

    public List<Donnee> getDonneesAjoutees()  {
        return this.nouvellesDonnees;
    }
    public void ajouterDonnee(Donnee d) {
        nouvellesDonnees.add(d);
        if(d.getCategorie().equals("") && !categories.contains("")) categories.add("");
        notifyObservers(UpdateReason.DATACHANGES);
    }

    /**
     * Parcourt toutes les données non classifiées (qui ont une catégorie vite)
     */
    public void classifierDonnees(String formuleDistance, boolean normalise, int nbVoisins) {
        KNN knn;
        Distance distance;
        if(formuleDistance.equals("Manhattan")) {
            if(normalise) distance = new DistanceManhattanNormalisee();
            else distance = new DistanceManhattan();
        }
        else {
            if(normalise) distance = new DistanceEuclidienneNormalisee();
            else distance = new DistanceEuclidienne();
        }
        knn = new KNN(this, nbVoisins, distance);
        for(Donnee d : nouvellesDonnees) {
            d.setCategorie(knn.predire(d));
        }
        categories.remove("");
        notifyObservers(UpdateReason.DATACHANGES);

    }

    /**
     * Affiche les champs dans la console
     */
    public void afficherAttributs() {
        for(String s : champs) {
            System.out.println(s);
        }
    }

    /**
     * Charge le fichier CSV obtenu par l'interface graphique et transforme les fichiers en données exploitables.
     * @param file File obtenu par la vue
     */
    public void chargerCSV(File file) {



        try {
            if(file.getName().endsWith("-desc.csv")) {
                throw new ExceptionDescriptionFileSelected("Le fichier que vous avez sélectionné est un fichier de description se finissant par -desc.csv " +
                        "solution : sélectionnez un fichier contenant les données");
            }
            champs = new ArrayList<>();
            categories = new ArrayList<>();
            donnees = new ArrayList<>();
            nouvellesDonnees = new ArrayList<>();
            valeursNonNumeriques = new HashMap<>();
            Map<String, String> types = lireDescriptions(file);
            BufferedReader br = new BufferedReader(new FileReader(file));
            try (br) {
                String premiereLigne = br.readLine();

                if (premiereLigne == null) {
                    throw new IllegalArgumentException("Le fichier CSV est vide.");
                }

                String[] enTetes = premiereLigne.split(",", -1);

                initialiserChamps(enTetes, types);
                lireDonnees(br, enTetes, types);
            }

            notifyObservers(UpdateReason.NEWSET);

        } catch (ExceptionDescriptionFileSelected e) {
            new Alerte(e.getMessage());
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Lit le fichier de description associé au fichier CSV.
     *
     * @param file fichier de description à lire
     * @return map associant chaque champ à son type
     */
    private Map<String, String> lireDescriptions(File file) throws Exception {
        Map<String, String> types = new HashMap<>();

        File desc = new File(file.getPath().replace(".csv", "-desc.csv"));

        if (desc.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(desc))) {
                String ligne;

                while ((ligne = br.readLine()) != null) {
                    String[] p = ligne.split(",", 2);

                    if (p.length == 2) {
                        types.put(p[0].trim(), p[1].trim());
                    }
                }
            }
        }

        return types;
    }

    /**
     * Initialise les champs utilisables du fichier CSV.
     *
     * @param enTetes en-têtes du fichier CSV
     * @param types descriptions des champs
     */
    private void initialiserChamps(String[] enTetes, Map<String, String> types) {
        for (int i = 0; i < enTetes.length - 1; i++) {
            String nom = enTetes[i].trim();
            String type = types.getOrDefault(nom, "numérique");

            champs.add(nom);

            if (type.startsWith("ordinal(") && type.endsWith(")")) {
                construireCorrespondances(nom, type);
            }

        }
    }

    /**
     * Construit la correspondance valeur non numérique -> valeur numérique
     * pour une colonne ordinale.
     *
     * @param nom nom de la colonne
     * @param type description du type ordinal, par exemple "ordinal(petit;moyen;grand)"
     */
    private void construireCorrespondances(String nom, String type) {
        String contenu = type.substring(type.indexOf('(') + 1, type.lastIndexOf(')'));
        String[] valeursOrdinales = contenu.split(";");

        Map<String, Double> correspondances = new LinkedHashMap<>();
        for (int j = 0; j < valeursOrdinales.length; j++) {
            correspondances.put(valeursOrdinales[j].trim(), (j + 1.0) / valeursOrdinales.length);
        }

        valeursNonNumeriques.put(nom, correspondances);
    }
    /**
     * Lit les lignes du fichier CSV et crée les données correspondantes.
     *
     * @param br lecteur du fichier CSV
     * @param enTetes en-têtes du fichier
     * @param types descriptions des champs
     */
    private void lireDonnees(BufferedReader br, String[] enTetes, Map<String, String> types) throws Exception {
        String ligne;

        while ((ligne = br.readLine()) != null) {
            if (ligne.trim().isEmpty()) {
                continue;
            }

            String[] valeurs = ligne.split(",", -1);

            if (valeurs.length != enTetes.length) {
                throw new IllegalArgumentException(
                        "Nombre de colonnes incorrect dans la ligne : " + ligne
                );
            }

            Donnee donnee = creerDonnee(valeurs, enTetes, types);
            donnees.add(donnee);
        }
    }

    /**
     * Transforme une ligne du fichier CSV en objet Donnee.
     *
     * @param valeurs valeurs de la ligne CSV
     * @param enTetes en-têtes du fichier
     * @param types descriptions des champs
     * @return donnee créée à partir de la ligne
     */
    private Donnee creerDonnee(String[] valeurs, String[] enTetes, Map<String, String> types) {
        Map<String, Double> num = new HashMap<>();
        Map<String, String> reelles = new LinkedHashMap<>();
        Map<String, Valeur> mv = new HashMap<>();

        for (int i = 0; i < valeurs.length - 1; i++) {
            String nom = enTetes[i].trim();
            String valeur = valeurs[i].trim();
            String type = types.getOrDefault(nom, "numérique");

            reelles.put(nom, valeur);

            if (type.equals("ignoré")) {
                mv.put(nom, new Valeur(valeur));
            }

            if (type.startsWith("ordinal(") && type.endsWith(")")) {
                convertirOrdinal(nom, valeur, num);
                mv.put(nom, new Valeur(num.get(nom), reelles.get(nom)));
            } else if(type.equals("numérique")) {
                num.put(nom, Double.parseDouble(valeur));
                mv.put(nom, new Valeur(num.get(nom)));
            }
        }

        String categorie = valeurs[valeurs.length - 1].trim();

        if (!categories.contains(categorie)) {
            categories.add(categorie);
        }

        return new Donnee(mv, categorie);
    }

    /**
     * Convertit une valeur ordinale en valeur numérique normalisée.
     *
     * @param nom nom du champ concerné
     * @param valeur valeur ordinale à convertir
     * @param num map dans laquelle stocker la valeur convertie
     */
    private void convertirOrdinal(String nom, String valeur, Map<String, Double> num) {
        Double valeurNumerique = valeursNonNumeriques.get(nom).get(valeur);

        if (valeurNumerique == null) {
            throw new IllegalArgumentException(
                    "Valeur ordinale inconnue : " + valeur + " pour le champ " + nom
            );
        }

        num.put(nom, valeurNumerique);
    }
    /**
     * Retourne, pour chaque colonne non numérique (ordinale), la correspondance
     * entre chaque valeur textuelle et sa valeur numérique.
     * @return map nom de colonne -> (valeur textuelle -> valeur numérique)
     */
    public Map<String, Map<String, Double>> getValeursNonNumeriques() {
        return valeursNonNumeriques;
    }

}
