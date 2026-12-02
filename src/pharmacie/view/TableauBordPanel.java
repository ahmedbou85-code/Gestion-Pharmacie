package pharmacie.view;

import pharmacie.dao.MedicamentDAO;
import pharmacie.dao.StatistiquesDAO;
import pharmacie.model.Medicament;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TableauBordPanel extends JPanel {

    private JLabel lblMedicaments;
    private JLabel lblClients;
    private JLabel lblFournisseurs;
    private JLabel lblVentes;
    private JLabel lblChiffreAffaires;
    private JLabel lblMiseAJour;
    private JLabel lblAlerte;
    private DefaultTableModel modeleFaibles;

    private StatistiquesDAO statistiquesDAO = new StatistiquesDAO();
    private MedicamentDAO medicamentDAO = new MedicamentDAO();

    public TableauBordPanel() {
        initComposants();
        actualiser();
    }

    private void initComposants() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ----- Haut : le bouton et les 5 cartes -----
        JPanel panelBouton = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnActualiser = new JButton("Actualiser");
        lblMiseAJour = new JLabel(" ");
        panelBouton.add(btnActualiser);
        panelBouton.add(lblMiseAJour);

        lblMedicaments = creerValeur();
        lblClients = creerValeur();
        lblFournisseurs = creerValeur();
        lblVentes = creerValeur();
        lblChiffreAffaires = creerValeur();

        JPanel cartes = new JPanel(new GridLayout(1, 5, 10, 0));
        cartes.add(creerCarte("Médicaments", lblMedicaments));
        cartes.add(creerCarte("Clients", lblClients));
        cartes.add(creerCarte("Fournisseurs", lblFournisseurs));
        cartes.add(creerCarte("Ventes", lblVentes));
        cartes.add(creerCarte("Chiffre d'affaires", lblChiffreAffaires));

        JPanel haut = new JPanel(new BorderLayout(0, 10));
        haut.add(panelBouton, BorderLayout.NORTH);
        haut.add(cartes, BorderLayout.CENTER);
        add(haut, BorderLayout.NORTH);

        // ----- Centre : les médicaments en stock faible -----
        String[] colonnes = {"ID", "Nom", "Quantité", "Seuil min."};
        modeleFaibles = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
        JTable table = new JTable(modeleFaibles);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(400);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Médicaments en stock faible"));
        add(scroll, BorderLayout.CENTER);

        // ----- Bas : le message d'alerte -----
        lblAlerte = new JLabel(" ");
        lblAlerte.setFont(new Font("Arial", Font.BOLD, 14));
        add(lblAlerte, BorderLayout.SOUTH);

        // ----- Événement -----
        btnActualiser.addActionListener(e -> actualiser());
    }

    // Le gros chiffre d'une carte (son texte sera donné par actualiser())
    private JLabel creerValeur() {
        JLabel lbl = new JLabel("-", SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 24));
        lbl.setForeground(new Color(0, 121, 107));
        return lbl;
    }

    // Une carte = un panneau avec un titre sur la bordure et un chiffre au centre
    private JPanel creerCarte(String titre, JLabel valeur) {
        JPanel carte = new JPanel(new BorderLayout());
        carte.setBorder(BorderFactory.createTitledBorder(titre));
        valeur.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        carte.add(valeur, BorderLayout.CENTER);
        return carte;
    }
        // Recharge tous les indicateurs depuis MySQL
    public void actualiser() {
        try {
            lblMedicaments.setText(String.valueOf(statistiquesDAO.nombreMedicaments()));
            lblClients.setText(String.valueOf(statistiquesDAO.nombreClients()));
            lblFournisseurs.setText(String.valueOf(statistiquesDAO.nombreFournisseurs()));
            lblVentes.setText(String.valueOf(statistiquesDAO.nombreVentes()));
            lblChiffreAffaires.setText(
                String.format("%.2f DH", statistiquesDAO.chiffreAffaires()));

            remplirStockFaible(medicamentDAO.listerStockFaible());

            lblMiseAJour.setText("Dernière mise à jour : "
                + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur de base de données :\n" + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void remplirStockFaible(List<Medicament> liste) {
        modeleFaibles.setRowCount(0);

        for (Medicament m : liste) {
            modeleFaibles.addRow(new Object[] {
                m.getIdMedicament(),
                m.getNom(),
                m.getQuantiteStock(),
                m.getSeuilMinimal()
            });
        }

        if (liste.isEmpty()) {
            lblAlerte.setForeground(new Color(0, 121, 107));
            lblAlerte.setText("Tous les stocks sont suffisants.");
        } else {
            lblAlerte.setForeground(new Color(170, 0, 0));
            lblAlerte.setText("ATTENTION : " + liste.size() + " médicament(s) en stock faible !");
        }
    }
}