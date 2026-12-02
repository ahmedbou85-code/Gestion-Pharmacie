
package pharmacie.view;

import pharmacie.dao.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StockPanel extends JPanel {

    private JTable table;
    private DefaultTableModel modele;
    private JLabel lblNombre;

    public StockPanel() {

        setLayout(new BorderLayout(10, 10));

        JLabel titre = new JLabel("Gestion du stock");
        titre.setFont(new Font("Arial", Font.BOLD, 22));

        lblNombre = new JLabel("Nombre de médicaments : 0");

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(titre, BorderLayout.WEST);
        haut.add(lblNombre, BorderLayout.EAST);

        add(haut, BorderLayout.NORTH);

        modele = new DefaultTableModel(
            new String[]{"ID", "Médicament", "Quantité", "Seuil minimal", "État"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(modele);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnActualiser = new JButton("Actualiser");
        btnActualiser.addActionListener(e -> chargerStock());

        JPanel bas = new JPanel();
        bas.add(btnActualiser);

        add(bas, BorderLayout.SOUTH);

        chargerStock();
    }

    private void chargerStock() {

        modele.setRowCount(0);

        String sql =
            "SELECT id_medicament, nom, quantite_stock, seuil_minimal, " +
            "CASE WHEN quantite_stock <= seuil_minimal " +
            "THEN 'Stock faible' ELSE 'Disponible' END AS etat_stock " +
            "FROM medicament ORDER BY quantite_stock ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int nombre = 0;

            while (rs.next()) {

                modele.addRow(new Object[]{
                    rs.getInt("id_medicament"),
                    rs.getString("nom"),
                    rs.getInt("quantite_stock"),
                    rs.getInt("seuil_minimal"),
                    rs.getString("etat_stock")
                });

                nombre++;
            }

            lblNombre.setText("Nombre de médicaments : " + nombre);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Erreur : " + e.getMessage()
            );
        }
    }
}
