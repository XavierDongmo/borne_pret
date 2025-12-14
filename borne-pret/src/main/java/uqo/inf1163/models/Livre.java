package uqo.inf1163.models;

public class Livre {
    private String titre;
    private String auteur;
    private String edition;
    private int annee;

    public Livre(String titre, String auteur, String edition, int annee) {
        this.titre = titre;
        this.auteur = auteur;
        this.edition = edition;
        this.annee = annee;
    }

    public String getTitre() { return titre; }
    public String getAuteur() { return auteur; }
    public String getEdition() { return edition; }
    public int getAnnee() { return annee; }

    @Override
    public String toString() {
        return titre + " - " + auteur + " (" + edition + ", " + annee + ")";
    }
}
