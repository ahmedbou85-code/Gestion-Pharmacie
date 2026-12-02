package pharmacie.dao;

import pharmacie.model.Medicament;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedicamentDAO {

    // Transforme la ligne courante du ResultSet en objet Medicament
    private Medicament extraireMedicament(ResultSet rs) throws SQLException {
        return new Medicament(
            rs.getInt("id_medicament"),
            rs.getString("nom"),
            rs.getDouble("prix_unitaire"),
            rs.getInt("quantite_stock"),
            rs.getInt("seuil_minimal")
        );
    }

    public void ajouter(Medicament m) throws SQLException {
        String sql = "INSERT INTO medicament (nom, prix_unitaire, quantite_stock, seuil_minimal) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, m.getNom());
            ps.setDouble(2, m.getPrixUnitaire());
            ps.setInt(3, m.getQuantiteStock());
            ps.setInt(4, m.getSeuilMinimal());
            ps.executeUpdate();
        }
    }

    public void modifier(Medicament m) throws SQLException {
        String sql = "UPDATE medicament "
                   + "SET nom = ?, prix_unitaire = ?, quantite_stock = ?, seuil_minimal = ? "
                   + "WHERE id_medicament = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, m.getNom());
            ps.setDouble(2, m.getPrixUnitaire());
            ps.setInt(3, m.getQuantiteStock());
            ps.setInt(4, m.getSeuilMinimal());
            ps.setInt(5, m.getIdMedicament());
            ps.executeUpdate();
        }
    }

    public void supprimer(int idMedicament) throws SQLException {
        String sql = "DELETE FROM medicament WHERE id_medicament = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idMedicament);
            ps.executeUpdate();
        }
    }

    public List<Medicament> listerTous() throws SQLException {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT * FROM medicament ORDER BY nom";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(extraireMedicament(rs));
            }
        }
        return liste;
    }

    // Recherche par nom (partiel) ou par identifiant (exact)
    public List<Medicament> rechercher(String texte) throws SQLException {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT * FROM medicament "
                   + "WHERE nom LIKE ? OR CAST(id_medicament AS CHAR) = ? "
                   + "ORDER BY nom";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + texte + "%");
            ps.setString(2, texte);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(extraireMedicament(rs));
                }
            }
        }
        return liste;
    }

    public List<Medicament> listerStockFaible() throws SQLException {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT * FROM medicament "
                   + "WHERE quantite_stock < seuil_minimal "
                   + "ORDER BY quantite_stock, nom";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(extraireMedicament(rs));
            }
        }
        return liste;
    }
}