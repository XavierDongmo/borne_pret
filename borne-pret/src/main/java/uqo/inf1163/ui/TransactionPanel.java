package uqo.inf1163.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import uqo.inf1163.models.*;

@SuppressWarnings("unused")
public class TransactionPanel extends JPanel {

    private SystemePret systeme;
    @SuppressWarnings("unused")
	private Usager usager;
    @SuppressWarnings("unused")
	private MainFrame parent;
    private JTextField champRFID;
    private JPanel panelListeExemplaires;
    private JButton btnAjouter;


    public TransactionPanel(MainFrame parent, SystemePret systeme, Usager usager) {
        this.parent = parent;
        this.systeme = systeme;
        this.usager = usager;

        setLayout(new BorderLayout());

        // SECTION TITRE
        JLabel labelBienvenue = new JLabel("Bienvenue, " + usager.getNom(), SwingConstants.CENTER);
        labelBienvenue.setFont(new Font("Arial", Font.BOLD, 18));
        add(labelBienvenue, BorderLayout.NORTH);

        // SECTION CENTRALE = RFID + liste exemplaires
        JPanel centre = new JPanel();
        centre.setLayout(new BoxLayout(centre, BoxLayout.Y_AXIS));
        centre.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // ----- Input RFID -----
        JPanel panelRFID = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelRFID.add(new JLabel("RFID : "));
        champRFID = new JTextField(10);
        panelRFID.add(champRFID);
        btnAjouter = new JButton("Ajouter");
        panelRFID.add(btnAjouter);

        centre.add(panelRFID);

        // ----- Liste des exemplaires -----
        JLabel labelListe = new JLabel("Exemplaires scannés :");
        labelListe.setFont(new Font("Arial", Font.BOLD, 14));
        centre.add(labelListe);

        panelListeExemplaires = new JPanel();
        panelListeExemplaires.setLayout(new BoxLayout(panelListeExemplaires, BoxLayout.Y_AXIS));
        panelListeExemplaires.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JScrollPane scroll = new JScrollPane(panelListeExemplaires);
        scroll.setPreferredSize(new Dimension(450, 200));

        centre.add(scroll);
        add(centre, BorderLayout.CENTER);

        // ----- PIED DE PAGE -----
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnTerminer = new JButton("Terminer emprunt");
        JButton btnDeconnexion = new JButton("Déconnexion");

        bas.add(btnTerminer);
        bas.add(btnDeconnexion);
        add(bas, BorderLayout.SOUTH);

        // ACTION : Ajouter exemplaire
        btnAjouter.addActionListener(e -> {
            ajouterExemplaire();
            mettreAJourBoutonAjouter();  // met à jour le bouton après ajout
        });

        // ACTION : enter = ajouter
        champRFID.addActionListener(e -> ajouterExemplaire());

        // ACTION : Terminer
        btnTerminer.addActionListener(e -> terminerTransaction());

        // ACTION : Déconnexion
        btnDeconnexion.addActionListener(e -> parent.switchPanel(new LoginPanel(parent, systeme)));

        // Démarrer nouvelle transaction
        systeme.commencerEmprunt(usager);
    }


    // ----- MÉTHODE D'AJOUT -----
    private void ajouterExemplaire() {
        String rfidStr = champRFID.getText().trim();

        if (rfidStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer un RFID.");
            return;
        }

        int rfid;
        try {
            rfid = Integer.parseInt(rfidStr);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "RFID invalide.");
            return;
        }
        Exemplaire ex = systeme.lireRFID(rfid);
        if (ex == null) {
            JOptionPane.showMessageDialog(this, "Aucun exemplaire trouvé.");
            return;
        }
        if (!ex.estDisponible()) {
            JOptionPane.showMessageDialog(this, "Exemplaire déjà emprunté.");
            return;
        }

        // AJOUT DANS LA TRANSACTION MÉTIER
        systeme.ajouterExemplaire(ex);

        // AJOUT DANS LA GUI
        ajouterLigneExemplaire(ex);
        champRFID.setText("");
    }


    // Vérifie si la limite d'emprunts est atteinte et active ou désactive le bouton Ajouter
    private void mettreAJourBoutonAjouter() {
        if (systeme.validerLimite()) {
            btnAjouter.setEnabled(true);
        } else {
            btnAjouter.setEnabled(false);
        }
    }

    // Crée une ligne "Livre + bouton supprimer"
    private void ajouterLigneExemplaire(Exemplaire ex) {
        JPanel ligne = new JPanel(new BorderLayout());
        ligne.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Texte du livre
        JLabel label = new JLabel("• " + ex.getLivre().getTitre() + " (RFID: " + ex.getCodeRFID() + ")");
        ligne.add(label, BorderLayout.WEST);

        // Bouton supprimer
        JButton btnSupprimer = new JButton("Supprimer");
        btnSupprimer.addActionListener(e -> {
            systeme.retirerExemplaire(ex);  // à ajouter dans SystemePret
            panelListeExemplaires.remove(ligne);
            panelListeExemplaires.revalidate();
            panelListeExemplaires.repaint();
            mettreAJourBoutonAjouter();  // met à jour le bouton après suppression
        });
        ligne.add(btnSupprimer, BorderLayout.EAST);

        panelListeExemplaires.add(ligne);
        panelListeExemplaires.revalidate();
        panelListeExemplaires.repaint();
    }


    private void terminerTransaction() {

        // 1 — Vérifier limite avant de terminer
        if (!systeme.validerFinTransaction()) {
            JOptionPane.showMessageDialog(this,
                    "Transaction refusée : limite de 3 exemplaires dépassée.");
            return;
        }

        // 2 — Demander reçu
        int choix = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous un reçu pour votre transaction ?",
                "Reçu",
                JOptionPane.YES_NO_OPTION
        );
        if (choix == JOptionPane.YES_OPTION) {
            afficherRecu();
        }

        // 3 — Fin de transaction
        JOptionPane.showMessageDialog(this, "Transaction complétée.");
        parent.switchPanel(new LoginPanel(parent, systeme));
    }


    private void afficherRecu() {
        String recu = systeme.genererRecu();

        JTextArea textArea = new JTextArea(recu);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        JOptionPane.showMessageDialog(this, scrollPane, "Reçu", JOptionPane.INFORMATION_MESSAGE);
    }
}
