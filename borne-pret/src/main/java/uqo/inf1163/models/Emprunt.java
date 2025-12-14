package uqo.inf1163.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Emprunt {
    private Usager usager;
    private List<Exemplaire> exemplaires;
    @SuppressWarnings("unused")
    private LocalDate dateEmprunt;

    public Emprunt(Usager usager) {
        this.usager = usager;
        this.exemplaires = new ArrayList<>();
        this.dateEmprunt = LocalDate.now();
    }

    public void ajouterExemplaire(Exemplaire ex) {
        exemplaires.add(ex);
    }

    public void retirerExemplaire(Exemplaire ex) {
        exemplaires.remove(ex);
    }

    public List<Exemplaire> getExemplaires() {
        return exemplaires;
    }

    public int getSommeExemplaires() {
        return exemplaires.size();
    }

    public Usager getUsager() { return usager; }
}
