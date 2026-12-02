package pharmacie.view;

import javax.swing.*;
import java.awt.*;

public class NouvelleVentePanel extends JPanel {

    public NouvelleVentePanel() {
        setLayout(new BorderLayout());

        JLabel titre = new JLabel(
            "Nouvelle vente",
            SwingConstants.CENTER
        );

        titre.setFont(new Font("Arial", Font.BOLD, 20));

        add(titre, BorderLayout.CENTER);
    }
}
