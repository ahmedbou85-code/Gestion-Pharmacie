package pharmacie;

import pharmacie.view.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Pas grave : Java utilisera son apparence par défaut
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}