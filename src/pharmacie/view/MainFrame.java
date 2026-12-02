package pharmacie.view;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Gestion de pharmacie");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComposants();
    }

    private void initComposants() {
        setLayout(new BorderLayout());

        // ----- Haut : titre + bouton Déconnexion -----
        JPanel haut = new JPanel(new BorderLayout());
        haut.setBackground(new Color(0, 121, 107));
        haut.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        JLabel lblTitre = new JLabel("Gestion de pharmacie");
        lblTitre.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitre.setForeground(Color.WHITE);
        haut.add(lblTitre, BorderLayout.WEST);

        JButton btnDeconnexion = new JButton("Déconnexion");
        haut.add(btnDeconnexion, BorderLayout.EAST);
        add(haut, BorderLayout.NORTH);

        // ----- Centre : les onglets -----
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Médicaments", new MedicamentPanel());        
        onglets.addTab("Fournisseurs", new FournisseurPanel());        
        onglets.addTab("Clients", new ClientPanel());
        onglets.addTab("Ventes", new VentesPanel());  
        onglets.addTab("Stocks", new StockPanel());
        onglets.addTab("Tableau de bord", new TableauBordPanel()); 
        add(onglets, BorderLayout.CENTER);

        // ----- Événement -----
        btnDeconnexion.addActionListener(e -> seDeconnecter());
    }

   

    private void seDeconnecter() {
        int choix = JOptionPane.showConfirmDialog(this,
            "Voulez-vous vous déconnecter ?",
            "Déconnexion", JOptionPane.YES_NO_OPTION);

        if (choix == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}