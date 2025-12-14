package uqo.inf1163;

import uqo.inf1163.models.SystemePret;
import uqo.inf1163.ui.MainFrame;

// Classe principale qui démarre l'application
public class App {

    public static void main(String[] args) {
        // Chemins vers tes fichiers Excel
        String catalogue = "C:\\Users\\xavie\\OneDrive\\Documents\\INF1163_Projet\\borne-pret\\borne-pret\\Documents\\catalogue.xlsx";
        String usagers = "C:\\Users\\xavie\\OneDrive\\Documents\\INF1163_Projet\\borne-pret\\borne-pret\\Documents\\usagers.xlsx";

        // Création du système de prêt
        SystemePret systeme = new SystemePret();

        // Chargement des données
        systeme.demarrer(catalogue, usagers);

        // Lancement GUI
        new MainFrame(systeme);
    }
}
