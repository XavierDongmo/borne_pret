package uqo.inf1163.models;

import java.util.HashMap;
import java.util.Map;

public class Catalogue {

    private Map<Integer, Exemplaire> exemplaires;

    public Catalogue() {
        exemplaires = new HashMap<>();
    }

    public void ajouterExemplaire(Exemplaire ex) {
        exemplaires.put(ex.getCodeRFID(), ex);
    }

    public Exemplaire trouverExemplaire(int rfid) {
        return exemplaires.get(rfid);
    }

    public void mettreAJour(Exemplaire ex) {
        exemplaires.put(ex.getCodeRFID(), ex);
    }

    public int getNombreExemplaires() {
        return exemplaires.size();
    }
}
