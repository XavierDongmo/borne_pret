package uqo.inf1163.models;

public class Usager {
    private String numCompte;
    private int nip;
    private String nom;
    private int nbEmpruntsActuels;

    public Usager(String numCompte, int nip, String nom) {
        this.numCompte = numCompte;
        this.nip = nip;
        this.nom = nom;
        this.nbEmpruntsActuels = 0;
    }

    public boolean validerNIP(int saisie) {
        return this.nip == saisie;
    }

    public void incrementerEmprunts(int n) {
        this.nbEmpruntsActuels += n;
    }

    public void decrementerEmprunts(int n) {
        this.nbEmpruntsActuels -= n;
    }

    public String getNumCompte() { return numCompte; }
    public String getNom() { return nom; }
    public int getNbEmpruntsActuels() { return nbEmpruntsActuels; }
}
