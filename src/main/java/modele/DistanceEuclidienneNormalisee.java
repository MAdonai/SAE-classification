package modele;

import java.util.List;
import java.util.Map;

public class DistanceEuclidienneNormalisee implements Distance {

    @Override
    public double calculer(Donnee d1, Donnee d2, List<String> champs, Map<String, Double> minimums, Map<String, Double> maximums) {
        double somme = 0;

        for (String champ : champs) {
            double amplitude = maximums.get(champ) - minimums.get(champ);
            double difference = 0;

            if (amplitude != 0) {
                difference = (d1.getValeur(champ).getDouble() - d2.getValeur(champ).getDouble()) / amplitude;
            }

            somme += difference * difference;
        }

        return Math.sqrt(somme);
    }
}
