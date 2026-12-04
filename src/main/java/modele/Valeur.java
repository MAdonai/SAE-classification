package modele;

public class Valeur {
    private String texte;
    private double valeur;
    private boolean ignore;

    public Valeur(double v, String t) {
        valeur = v;
        texte = t;
        ignore = false;
        if(texte == null) texte = "";
    }
    public Valeur(double v, String t, boolean i) {
        valeur = v;
        texte = t;
        ignore = i;
        if(texte == null) texte = "";
    }
    public Valeur(double v) {
        valeur = v;
        texte = "";
        ignore = false;
    }
    public Valeur(String t) {
        valeur = 0d;
        texte = t;
        ignore = true;
        if (texte == null)
            texte = "";
    }
    public void setDouble(double d) {
        valeur = d;
    }
    public double getDouble() {
        return valeur;
    }
    public String getTexte() {
        return texte;
    }
    public boolean isIgnore() {
        return ignore;
    }
    public String toString() {
        String s;
        if(texte.isEmpty()) s = String.valueOf(valeur);
        else s = texte;
        return s;
    }
}
