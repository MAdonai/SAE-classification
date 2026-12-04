import modele.Donnee;
import modele.EnsembleDonnees;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;


public class TestEnsembleDonnees {
    private EnsembleDonnees ed;
    @BeforeEach
    public void startUp() {
        ed = new EnsembleDonnees();
    }
    @Test
    public void testChamps() {
        List<String> champs = new ArrayList<>();
        champs.add("A");
        champs.add("B");
        ed.setChamps(champs);
        List<String> champsTest = ed.getChamps();
        assertEquals("A", champsTest.get(0));
        assertEquals("B", champsTest.get(1));
    }
    @Test
    public void testsDonnees() {
        List<Double> lf = new ArrayList<>();
        lf.add(2.71);
        lf.add(3.14);
        lf.add(67.67);
        lf.add(1420.67);
        List<String> ch = new ArrayList<>();
        ch.add("A");
        ch.add("B");
        ch.add("C");
        ch.add("D");
        Donnee d = new Donnee(lf, ch ,"lorenzo");
        ed.ajouterDonnee(d);
        assertEquals(1, ed.getDonneesAjoutees().size());

        Donnee donneeAjoutee = ed.getDonneesAjoutees().get(0);

        assertEquals("lorenzo", donneeAjoutee.getCategorie());
        assertEquals(2.71, donneeAjoutee.getValeur("A").getDouble(), 0.0001);
        assertEquals(67.67, donneeAjoutee.getValeur("C").getDouble(), 0.0001);
    }
}
