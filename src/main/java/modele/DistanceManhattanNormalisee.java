package modele;

import java.util.List;
import java.util.Map;

public class DistanceManhattanNormalisee implements Distance {

    @Override
    public double calculer(Donnee d1, Donnee d2, List<String> champs, Map<String, Double> minimums, Map<String, Double> maximums) {
        double somme = 0;

        for (String champ : champs) {
            double amplitude = maximums.get(champ) - minimums.get(champ);

            if (amplitude != 0) {
                somme += Math.abs(d1.getValeur(champ).getDouble() - d2.getValeur(champ).getDouble()) / amplitude;
            }
        }

        return somme;
    }
}
