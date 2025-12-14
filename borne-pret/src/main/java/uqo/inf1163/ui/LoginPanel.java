package uqo.inf1163.ui;

import javax.swing.*;
import java.awt.*;
import uqo.inf1163.models.SystemePret;
import uqo.inf1163.models.Usager;

public class LoginPanel extends JPanel {

    public LoginPanel(MainFrame parent, SystemePret systeme) {

        // === LAYOUT GLOBAL (centre la carte) ===
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 245, 245));

        JPanel card = new JPanel();
        card.setLayout(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 0, 8, 0);
        c.fill = GridBagConstraints.HORIZONTAL;

        // === TITRE ===
        JLabel titre = new JLabel("Connexion");
        titre.setFont(new Font("SansSerif", Font.BOLD, 20));
        titre.setHorizontalAlignment(SwingConstants.CENTER);

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        card.add(titre, c);

        // === LABEL + CHAMP COMPTE ===
        JLabel labelCompte = new JLabel("Numéro de compte :");
        labelCompte.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JTextField champCompte = new JTextField();
        champCompte.setPreferredSize(new Dimension(200, 28));

        c.gridwidth = 1;
        c.gridx = 0;
        c.gridy = 1;
        card.add(labelCompte, c);

        c.gridx = 1;
        c.gridy = 1;
        card.add(champCompte, c);

        // === LABEL + CHAMP NIP ===
        JLabel labelNip = new JLabel("NIP :");
        labelNip.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JPasswordField champNip = new JPasswordField();
        champNip.setPreferredSize(new Dimension(200, 28));

        c.gridx = 0;
        c.gridy = 2;
        card.add(labelNip, c);

        c.gridx = 1;
        c.gridy = 2;
        card.add(champNip, c);

        // === BOUTON ===
        JButton boutonLogin = new JButton("Connexion");
        boutonLogin.setFont(new Font("SansSerif", Font.BOLD, 14));
        boutonLogin.setBackground(new Color(70, 130, 180));
        boutonLogin.setForeground(Color.WHITE);
        boutonLogin.setFocusPainted(false);
        boutonLogin.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        card.add(boutonLogin, c);

        // === ACTION LOGIN ===
        boutonLogin.addActionListener(e -> {
            String compte = champCompte.getText().trim();
            String nip = new String(champNip.getPassword()).trim();

            Usager u = systeme.authentifier(compte, nip);

            if (u != null) {
                JOptionPane.showMessageDialog(LoginPanel.this, "Connexion réussie !");
                parent.switchPanel(new TransactionPanel(parent, systeme, u));
            } else {
                JOptionPane.showMessageDialog(LoginPanel.this,
                        "Compte ou NIP invalide.",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // Ajout de la carte centrée
        add(card);
    }
}
