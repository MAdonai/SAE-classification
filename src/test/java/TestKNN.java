import modele.*;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestKNN {

    private File fichierRessource(String nom) throws URISyntaxException {
        String chemin = "/Jeux de données jalon 2-20261113/" + nom;
        URL ressource = getClass().getResource(chemin);
        assertNotNull(ressource, "Ressource introuvable : " + chemin);
        return new File(ressource.toURI());
    }

    private EnsembleDonnees charger(String nom) throws URISyntaxException {
        EnsembleDonnees ensemble = new EnsembleDonnees();
        ensemble.chargerCSV(fichierRessource(nom));
        return ensemble;
    }

    @Test
    public void testChargementJeuJalon2Complet() throws Exception {
        EnsembleDonnees ensemble = charger("jalon2-example.csv");

        assertEquals(150, ensemble.getDonnees().size());
        assertEquals(List.of("A", "B", "C", "Size", "Color", "Open"), ensemble.getChamps());
        assertTrue(ensemble.getCategories().containsAll(List.of("Foo", "Bar", "Qix")));
        assertEquals("Foo", ensemble.getDonnee(0).getCategorie());
    }

    @Test
    public void testChargementJeuJalon2PourKnn() throws Exception {
        EnsembleDonnees ensemble = charger("jalon2-example-for-knn.csv");

        assertEquals(150, ensemble.getDonnees().size());
        assertEquals(List.of("C", "Open", "Color"), ensemble.getChamps());
        assertTrue(ensemble.getChamps().contains("Color"));
        assertEquals("yellow", ensemble.getDonnee(0).getValeur("Color").getTexte());
    }

    @Test
    public void testChargementJeuJalon2SimplePourKnn() throws Exception {
        EnsembleDonnees ensemble = charger("jalon2-simple-example-for-knn.csv");

        assertEquals(154, ensemble.getDonnees().size());
        assertEquals(List.of("C", "Open"), ensemble.getChamps());
    }

    @Test
    public void testConversionDesValeursOrdinalesDeLaSae() throws Exception {
        EnsembleDonnees ensemble = charger("jalon2-example.csv");

        assertEquals(1.0 / 6.0, ensemble.getDonnee(0).getValeur("Size").getDouble(), 0.0001);

        assertEquals(1.0, ensemble.getDonnee(0).getValeur("Open").getDouble(), 0.0001);
        assertEquals("false", ensemble.getDonnee(0).getValeur("Open").getTexte());
    }

    @Test
    public void testDistancesSurJeuReelSae() throws Exception {
        EnsembleDonnees ensemble = charger("jalon2-simple-example-for-knn.csv");
        Donnee premiere = ensemble.getDonnee(0);
        Donnee deuxieme = ensemble.getDonnee(1);

        KNN euclidienne = new KNN(ensemble, 1, new DistanceEuclidienne());
        KNN manhattan = new KNN(ensemble, 1, new DistanceManhattan());

        assertEquals(Math.sqrt(0.26), euclidienne.calculerDistance(premiere, deuxieme), 0.0001);
        assertEquals(0.6, manhattan.calculerDistance(premiere, deuxieme), 0.0001);
    }

    @Test
    public void testDistancesNormalisees() throws Exception {
        EnsembleDonnees ensemble = charger("jalon2-simple-example-for-knn.csv");
        Donnee premiere = ensemble.getDonnee(0);
        Donnee deuxieme = ensemble.getDonnee(1);

        KNN euclidienne = new KNN(ensemble, 1, new DistanceEuclidienneNormalisee());
        KNN manhattan = new KNN(ensemble, 1, new DistanceManhattanNormalisee());

        assertTrue(Double.isFinite(euclidienne.calculerDistance(premiere, deuxieme)));
        assertTrue(Double.isFinite(manhattan.calculerDistance(premiere, deuxieme)));
        assertTrue(euclidienne.calculerDistance(premiere, deuxieme) >= 0);
        assertTrue(manhattan.calculerDistance(premiere, deuxieme) >= 0);
    }

    @Test
    public void testVoisinsEtPredictionSurJeuReel() throws Exception {
        EnsembleDonnees ensemble = charger("jalon2-simple-example-for-knn.csv");
        KNN knn = new KNN(ensemble, 3, new DistanceEuclidienne());

        List<Donnee> voisins = knn.trouverVoisins(ensemble.getDonnee(0));
        assertEquals(3, voisins.size());
        String prediction = knn.predire(ensemble.getDonnee(0));
        assertNotNull(prediction);
        assertTrue(ensemble.getCategories().contains(prediction));
    }

    @Test
    public void testKInvalide() throws Exception {
        EnsembleDonnees ensemble = charger("jalon2-simple-example-for-knn.csv");

        assertThrows(IllegalArgumentException.class, () -> new KNN(ensemble, 0, new DistanceEuclidienne()));
        assertThrows(IllegalArgumentException.class, () -> new KNN(ensemble, ensemble.getDonnees().size() + 1, new DistanceEuclidienne()));
    }

    @Test
    public void testEnsembleVide() {
        EnsembleDonnees vide = new EnsembleDonnees();
        assertThrows(IllegalArgumentException.class, () -> new KNN(vide, 1, new DistanceEuclidienne()));
    }

    @Test
    public void testChargementSuccessifRemplaceLeJeuPrecedent() throws Exception {
        EnsembleDonnees ensemble = charger("jalon2-example.csv");
        assertEquals(150, ensemble.getDonnees().size());

        ensemble.chargerCSV(fichierRessource("jalon2-simple-example-for-knn.csv"));

        assertEquals(154, ensemble.getDonnees().size());
        assertEquals(List.of("C", "Open"), ensemble.getChamps());
    }
}
