package uqo.inf1163.models;

import java.util.HashMap;
import java.util.Map;
import java.util.Iterator;
import java.time.LocalDate;
import java.io.File;
import java.io.FileInputStream;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;



public class SystemePret {
    private Catalogue catalogue;
    private Map<String, Usager> usagers;
    private Emprunt empruntCourant;


    public SystemePret() {
        catalogue = new Catalogue();
        usagers = new HashMap<>();
    }


    // Initialisation du système avec les fichiers Excel
    public void demarrer(String fichierCatalogue, String fichierUsagers) {
        try {
            System.out.println("=== Chargement des données ===");
            // ======= CHARGEMENT CATALOGUE =======

            // Vérification des fichiers
            System.out.println("Chargement catalogue depuis : " + fichierCatalogue);
            System.out.println("Fichier existe ? " + new File(fichierCatalogue).exists());

            FileInputStream fileCat = new FileInputStream(new File(fichierCatalogue));
            Workbook wbCat = new XSSFWorkbook(fileCat);
            Sheet sheetCat = wbCat.getSheetAt(0);
            //iterator pour parcourir les lignes
            Iterator<Row> rows = sheetCat.iterator();
            rows.next(); // sauter l'en-tête
            //parcourir les lignes restantes
            while (rows.hasNext()) {
                Row row = rows.next();

                // lire les cellules
                // ======= RFID ==============
                Cell cellRFID = row.getCell(0);
                int rfid;
                if (cellRFID.getCellType() == CellType.NUMERIC) {
                    rfid = (int) cellRFID.getNumericCellValue();
                } else {
                    rfid = Integer.parseInt(cellRFID.getStringCellValue().trim());
                }
                // ========= Titre =============
                String titre = row.getCell(1).getStringCellValue();
                // ========= Auteur ============
                String auteur = row.getCell(2).getStringCellValue();
                // ======== Edition ============
                String edition = row.getCell(3).getStringCellValue();
                // ======== Année ==============
                Cell cellAnnee = row.getCell(4);
                int annee;
                if (cellAnnee.getCellType() == CellType.NUMERIC) {
                    annee = (int) cellAnnee.getNumericCellValue();
                } else {
                    annee = Integer.parseInt(cellAnnee.getStringCellValue().trim());
                }

                // créer les objets Livre et Exemplaire
                Livre livre = new Livre(titre, auteur, edition, annee);
                Exemplaire ex = new Exemplaire(rfid, livre);
                // ajouter l'exemplaire au catalogue
                catalogue.ajouterExemplaire(ex);
            }
            wbCat.close();
            fileCat.close();
            // afficher le nombre d'exemplaires chargés
            System.out.println("Catalogue chargé : " + catalogue.getNombreExemplaires() + " exemplaires.");

            // ======= CHARGEMENT USAGERS =======

            // Vérification des fichiers
            System.out.println("Chargement usagers depuis : " + fichierUsagers);
            System.out.println("Fichier existe ? " + new File(fichierUsagers).exists());

            FileInputStream fileUsr = new FileInputStream(new File(fichierUsagers));
            Workbook wbUsr = new XSSFWorkbook(fileUsr);
            Sheet sheetUsr = wbUsr.getSheetAt(0);
            rows = sheetUsr.iterator();
            rows.next(); // sauter l'en-tête
            //parcourir les lignes restantes
            while (rows.hasNext()) {
                Row row = rows.next();

                // lire les cellules
                // ======= Numéro de compte =======
                String numCompte = row.getCell(0).getStringCellValue();
                // ======= NIP ====================
                Cell cellNip = row.getCell(1);
                int nip;
                if (cellNip.getCellType() == CellType.NUMERIC) {
                    nip = (int) cellNip.getNumericCellValue();
                } else {
                    nip = Integer.parseInt(cellNip.getStringCellValue().trim());
                }
                // ======= Nom ====================
                String nom = row.getCell(2).getStringCellValue();

                // créer l'objet Usager
                Usager u = new Usager(numCompte, nip, nom);
                usagers.put(numCompte, u);
            }
            wbUsr.close();
            fileUsr.close();
            // afficher le nombre d'usagers chargés
            System.out.println("Usagers chargés : " + usagers.size());

            // ======= FIN DU CHARGEMENT =======
            System.out.println("=== Système démarré avec succès ===");

        } catch (Exception e) {
            System.out.println("Erreur lors du chargement des fichiers Excel !");
            e.printStackTrace();
        }
    }


    // Convertir les entrées d'authentification en objet Usager
    public Usager authentifier(String numCompte, String nipStr) {
        if (numCompte == null || nipStr == null) return null;
        // Nettoyer les entrées
        numCompte = numCompte.trim();
        nipStr = nipStr.trim();
        // Convertir le NIP en entier et identifier l'usager
        try {
            int nip = Integer.parseInt(nipStr);
            return identifierUsager(numCompte, nip);
        } catch (NumberFormatException e) {
            return null;
        }
    }


    // Identifier un usager par son numéro de compte et NIP
    public Usager identifierUsager(String numCompte, int nip) {
        Usager u = usagers.get(numCompte);
        if (u == null) {
            return null; // usager n'existe pas
        }
        if (!u.validerNIP(nip)) {
            return null; // NIP incorrect
        }
        return u;
    }


    // Commencer une nouvelle transaction d'emprunt pour un usager
    public void commencerEmprunt(Usager u) {
        this.empruntCourant = new Emprunt(u);
        System.out.println("Nouvelle transaction pour : " + u.getNom());
    }


    // Valider la limite d'exemplaires empruntables
    public boolean validerLimite() {
        int max = 3;
        // nombre d’exemplaires déjà scannés dans cette transaction
        int total = empruntCourant.getSommeExemplaires();
        return total < max;
    }


    // Trouver un livre par son code RFID (en chaîne de caractères)
    public Livre trouverLivreParRFID(String rfidStr) {
        if (rfidStr == null) return null;
        rfidStr = rfidStr.trim();

        try {
            int rfid = Integer.parseInt(rfidStr);
            Exemplaire ex = lireRFID(rfid); // méthode existante
            if (ex == null) return null;
            return ex.getLivre();
        } catch (NumberFormatException e) {
            return null;
        }
    }


    // Lire un exemplaire par son code RFID
    public Exemplaire lireRFID(int rfid) {
        return catalogue.trouverExemplaire(rfid);
    }

    // Ajouter un exemplaire à l'emprunt courant
    public boolean ajouterExemplaire(Exemplaire ex) {
        if (ex == null) {
            System.out.println("RFID inconnu.");
            return false;
        }
        if (!ex.estDisponible()) {
            System.out.println("Exemplaire déjà emprunté !");
            return false;
        }

        ex.marquerEmprunte();
        empruntCourant.ajouterExemplaire(ex);
        catalogue.mettreAJour(ex);
        System.out.println("Ajouté : " + ex.getLivre().getTitre());
        return true;
    }


    // Retirer un exemplaire de l'emprunt courant
    public void retirerExemplaire(Exemplaire ex) {
        System.out.println("Avant suppression : " + empruntCourant.getSommeExemplaires());
        boolean removed = empruntCourant.getExemplaires().remove(ex);
        System.out.println("remove() a retourné : " + removed);

        if (removed) {
            ex.marquerRendu();
            catalogue.mettreAJour(ex);
        }
        System.out.println("Après suppression : " + empruntCourant.getSommeExemplaires());
    }


    // Terminer la transaction et afficher le reçu si demandé
    public void terminerTransaction(boolean imprimerRecu) {
        // Vérifier qu'une transaction est en cours
        if (empruntCourant == null) {
            System.out.println("Aucune transaction en cours.");
            return;
        }
        // Vérifier la limite d'emprunts
        if (!validerLimite()) {
            System.out.println("Transaction refusée : limite d'emprunts dépassée.");
            empruntCourant = null;
            return;
        }
        // Récupérer l’usager et le nombre d’exemplaires
        Usager u = empruntCourant.getUsager();
        int nbEx = empruntCourant.getSommeExemplaires();
        // Mettre à jour le nombre total d’emprunts de l’usager
        u.incrementerEmprunts(nbEx);
        // Générer le reçu si demandé par la GUI
        if (imprimerRecu) {
            String recu = genererRecu();
            System.out.println(recu);
        }
        // Confirmation console (ou log)
        System.out.println("Transaction complétée pour " 
                + u.getNom() + " (" + nbEx + " exemplaire(s)).");
        // Clôturer la transaction
        empruntCourant = null;
    }


    public String genererRecu() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== REÇU DE TRANSACTION ===\n");
        sb.append("Usager : ").append(empruntCourant.getUsager().getNom()).append("\n");
        sb.append("Date : ").append(LocalDate.now()).append("\n\n");
        sb.append("Exemplaires empruntés :\n");

        for (Exemplaire ex : empruntCourant.getExemplaires()) {
            sb.append(" - ").append(ex.getLivre().getTitre())
            .append(" (RFID: ").append(ex.getCodeRFID()).append(")\n");
        }

        sb.append("\nMerci d’avoir utilisé la borne !");
        return sb.toString();
    }


    public boolean validerFinTransaction() {
        return empruntCourant.getSommeExemplaires() <= 3;
    }
}
