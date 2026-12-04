package modele;

import java.util.*;

public class KNN {

    private final EnsembleDonnees ensemble;
    private final Distance distance;
    private final int k;
    private final List<String> champs;
    private final Map<String, Double> minimums = new HashMap<>();
    private final Map<String, Double> maximums = new HashMap<>();

    /**
     * Initialise un objet pour l'algo KNN
     * @param ensemble l'ensemble de données utilisé
     * @param k le nombre de voisins
     * @param distance la formule de distance utilisée
     */
    public KNN(EnsembleDonnees ensemble, int k, Distance distance) {
        if (ensemble == null) {
            throw new IllegalArgumentException("L'ensemble de données ne peut pas être null.");
        }
        if (distance == null) {
            throw new IllegalArgumentException("La distance ne peut pas être null.");
        }
        if (k <= 0) {
            throw new IllegalArgumentException("k doit être supérieur à 0.");
        }
        if (ensemble.getDonnees().isEmpty()) {
            throw new IllegalArgumentException("L'ensemble de données est vide.");
        }
        if (k > ensemble.getDonnees().size()) {
            throw new IllegalArgumentException("k ne peut pas dépasser le nombre de données d'apprentissage.");
        }

        this.ensemble = ensemble;
        this.k = k;
        this.distance = distance;
        this.champs = new  ArrayList<>();

        for (String champ : ensemble.getChamps()) {
            if (!ensemble.getDonnee(0).getValeur(champ).isIgnore()) {
                this.champs.add(champ);
            }
        }

        if (champs.isEmpty()) {
            throw new IllegalArgumentException("Aucun champ numérique utilisable.");
        }

        calculerBornes();
    }

    private void calculerBornes() {
        for (String champ : champs) {
            double min = Double.POSITIVE_INFINITY;
            double max = Double.NEGATIVE_INFINITY;

            for (Donnee donnee : ensemble.getDonnees()) {
                double valeur = donnee.getValeur(champ).getDouble();
                if (!Double.isFinite(valeur)) {
                    throw new IllegalArgumentException("Valeur non finie dans le champ '" + champ + "'.");
                }
                min = Math.min(min, valeur);
                max = Math.max(max, valeur);
            }

            minimums.put(champ, min);
            maximums.put(champ, max);
        }
    }

    public double calculerDistance(Donnee d1, Donnee d2) {
        if (d1 == null || d2 == null) {
            throw new IllegalArgumentException("Les deux données doivent être renseignées.");
        }
        return distance.calculer(d1, d2, champs, minimums, maximums);
    }

    public List<Donnee> trouverVoisins(Donnee donnee) {
        if (donnee == null) {
            throw new IllegalArgumentException("La donnée à comparer ne peut pas être null.");
        }

        List<Donnee> voisins = new ArrayList<>(ensemble.getDonnees());
        voisins.sort(Comparator.comparingDouble(voisin -> calculerDistance(donnee, voisin)));

        return new ArrayList<>(voisins.subList(0, k));
    }

    public String predire(Donnee donnee) {
        List<Donnee> voisins = trouverVoisins(donnee);
        Map<String, Integer> occurrences = new LinkedHashMap<>();
        for (Donnee voisin : voisins) {
            String categorie = voisin.getCategorie();
            occurrences.put(categorie, occurrences.getOrDefault(categorie, 0) + 1);
        }

        String categorieMajoritaire = null;
        int maximum = -1;
        for (Map.Entry<String, Integer> entree : occurrences.entrySet()) {
            if (entree.getValue() > maximum) {
                maximum = entree.getValue();
                categorieMajoritaire = entree.getKey();
            }
        }
        return categorieMajoritaire;
    }

    public int getK() {
        return k;
    }

    public List<String> getChamps() {
        return new ArrayList<>(champs);
    }
}
