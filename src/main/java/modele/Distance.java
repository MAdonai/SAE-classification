package modele;

import java.util.List;
import java.util.Map;

public interface Distance {
    double calculer(
            Donnee d1,
            Donnee d2,
            List<String> champs,
            Map<String, Double> minimums,
            Map<String, Double> maximums
    );
}
