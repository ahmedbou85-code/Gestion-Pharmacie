package pharmacie.view;

import pharmacie.dao.VenteDAO;
import pharmacie.model.LigneVente;
import pharmacie.model.VenteResume;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ListeVentesPanel extends JPanel {

    private JTable tableVentes;
    private DefaultTableModel modeleVentes;
    private DefaultTableModel modeleDetail;
    private JLabel lblNombre;
    private JLabel lblTotalDetail;

    private VenteDAO venteDAO = new VenteDAO();

    public ListeVentesPanel() {
        initComposants();
        chargerVentes();
    }

    private void initComposants() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ----- Haut : le bouton Actualiser -----
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnActualiser = new JButton("Actualiser");
        lblNombre = new JLabel();
        haut.add(btnActualiser);
        haut.add(lblNombre);
        add(haut, BorderLayout.NORTH);

        // ----- Centre : le tableau des ventes -----
        modeleVentes = creerModeleNonEditable(new String[] {"N°", "Date", "Client", "Total (DH)"});
        tableVentes = new JTable(modeleVentes);
        tableVentes.setRowHeight(25);
        tableVentes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableVentes.getTableHeader().setReorderingAllowed(false);
        tableVentes.getColumnModel().getColumn(0).setPreferredWidth(50);
        tableVentes.getColumnModel().getColumn(1).setPreferredWidth(150);
        tableVentes.getColumnModel().getColumn(2).setPreferredWidth(300);
        tableVentes.getColumnModel().getColumn(3).setPreferredWidth(100);

        JScrollPane scrollVentes = new JScrollPane(tableVentes);
        scrollVentes.setBorder(BorderFactory.createTitledBorder(
            "Ventes enregistrées (cliquez sur une ligne pour voir le détail)"));

        // ----- Centre : le tableau du détail -----
        modeleDetail = creerModeleNonEditable(
            new String[] {"ID", "Médicament", "Prix (DH)", "Quantité", "Sous-total (DH)"});
        JTable tableDetail = new JTable(modeleDetail);
        tableDetail.setRowHeight(25);
        tableDetail.getTableHeader().setReorderingAllowed(false);
        tableDetail.getColumnModel().getColumn(0).setPreferredWidth(50);
        tableDetail.getColumnModel().getColumn(1).setPreferredWidth(350);

        JScrollPane scrollDetail = new JScrollPane(tableDetail);
        scrollDetail.setBorder(BorderFactory.createTitledBorder("Détail de la vente"));

        JPanel centre = new JPanel(new GridLayout(2, 1, 0, 10));
        centre.add(scrollVentes);
        centre.add(scrollDetail);
        add(centre, BorderLayout.CENTER);

        // ----- Bas : le total de la vente sélectionnée -----
        lblTotalDetail = new JLabel(" ");
        lblTotalDetail.setFont(new Font("Arial", Font.BOLD, 16));
        add(lblTotalDetail, BorderLayout.SOUTH);

        // ----- Événements -----
        btnActualiser.addActionListener(e -> chargerVentes());

        tableVentes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                afficherDetail();
            }
        });
    }

    private DefaultTableModel creerModeleNonEditable(String[] colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }

        };
    }
        private void chargerVentes() {
        modeleVentes.setRowCount(0);
        modeleDetail.setRowCount(0);
        lblTotalDetail.setText(" ");

        try {
            List<VenteResume> ventes = venteDAO.listerTous();

            for (VenteResume v : ventes) {
                modeleVentes.addRow(new Object[] {
                    v.getIdVente(),
                    v.getDateFormatee(),
                    v.getNomClient(),
                    v.getTotal()
                });
            }

            lblNombre.setText(ventes.size() + " vente(s) affichée(s)");
        } catch (SQLException ex) {
            afficherErreur(ex);
        }
    }

    private void afficherDetail() {
        modeleDetail.setRowCount(0);
        lblTotalDetail.setText(" ");

        int ligne = tableVentes.getSelectedRow();
        if (ligne == -1) {
            return;
        }

        int idVente = (Integer) modeleVentes.getValueAt(ligne, 0);
        double total = (Double) modeleVentes.getValueAt(ligne, 3);

        try {
            for (LigneVente l : venteDAO.listerLignes(idVente)) {
                modeleDetail.addRow(new Object[] {
                    l.getIdMedicament(),
                    l.getNomMedicament(),
                    l.getPrixUnitaire(),
                    l.getQuantite(),
                    l.getSousTotal()
                });
            }

            lblTotalDetail.setText(String.format("Vente n° %d - Total : %.2f DH", idVente, total));
        } catch (SQLException ex) {
            afficherErreur(ex);
        }
    }

    private void afficherErreur(SQLException ex) {
        JOptionPane.showMessageDialog(this,
            "Erreur de base de données :\n" + ex.getMessage(),
            "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}

    