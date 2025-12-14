package uqo.inf1163.models;

public class Exemplaire {
    private int codeRFID;
    private boolean statut;
    private Livre livre;

    public Exemplaire(int codeRFID, Livre livre) {
        this.codeRFID = codeRFID;
        this.livre = livre;
        this.statut = true; // Par défaut, un exemplaire est disponible
    }

    public boolean estDisponible() {
        return statut;
    }

    public void marquerEmprunte() {
        statut = false;
    }

    public void marquerRendu() {
        statut = true;
    }

    public int getCodeRFID() { return codeRFID; }
    public Livre getLivre() { return livre; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Exemplaire)) return false;
        Exemplaire other = (Exemplaire) o;
        return this.codeRFID == other.codeRFID;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(codeRFID);
    }
}
