package uqo.inf1163.ui;

import javax.swing.*;
import java.awt.*;
import uqo.inf1163.models.SystemePret;

public class MainFrame extends JFrame {

    @SuppressWarnings("unused")
    private SystemePret systeme;

    public MainFrame(SystemePret systeme) {
        this.systeme = systeme;

        setTitle("Borne de prêt - INF1163");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null); // centrer la fenêtre
        setLayout(new BorderLayout());

        // Panel de départ : authentification
        switchPanel(new LoginPanel(this, systeme));

        setVisible(true);
    }

    // Méthode utilitaire pour changer d'écran
    public void switchPanel(JPanel panel) {
        getContentPane().removeAll();
        getContentPane().add(panel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}
