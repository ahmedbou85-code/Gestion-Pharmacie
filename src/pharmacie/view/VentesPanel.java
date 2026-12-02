package pharmacie.view;

import javax.swing.*;
import java.awt.*;

public class VentesPanel extends JPanel {

    public VentesPanel() {
        setLayout(new BorderLayout());

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Nouvelle vente", new NouvelleVentePanel());
        onglets.addTab("Liste des ventes", new ListeVentesPanel());
        add(onglets, BorderLayout.CENTER);
    }
}