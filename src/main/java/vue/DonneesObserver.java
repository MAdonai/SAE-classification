package vue;

import modele.EnsembleDonnees;

public interface DonneesObserver {
    void updateNuage(EnsembleDonnees ed);
    void updateNouvelEnsemble(EnsembleDonnees ed);
    void updateNewWindow(EnsembleDonnees ed);
}
