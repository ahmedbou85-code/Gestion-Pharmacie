package pharmacie.dao;

import pharmacie.model.Fournisseur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAO {

    private Fournisseur extraireFournisseur(ResultSet rs) throws SQLException {
        return new Fournisseur(
            rs.getInt("id_fournisseur"),
            rs.getString("nom"),
            rs.getString("telephone"),   // null si la colonne est NULL
            rs.getString("adresse")
        );
    }

    public void ajouter(Fournisseur f) throws SQLException {
        String sql = "INSERT INTO fournisseur (nom, telephone, adresse) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, f.getNom());
            ps.setString(2, f.getTelephone());   // null devient NULL dans MySQL
            ps.setString(3, f.getAdresse());
            ps.executeUpdate();
        }
    }

    public void modifier(Fournisseur f) throws SQLException {
        String sql = "UPDATE fournisseur SET nom = ?, telephone = ?, adresse = ? "
                   + "WHERE id_fournisseur = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, f.getNom());
            ps.setString(2, f.getTelephone());
            ps.setString(3, f.getAdresse());
            ps.setInt(4, f.getIdFournisseur());
            ps.executeUpdate();
        }
    }

    public void supprimer(int idFournisseur) throws SQLException {
        String sql = "DELETE FROM fournisseur WHERE id_fournisseur = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idFournisseur);
            ps.executeUpdate();
        }
    }

    public List<Fournisseur> listerTous() throws SQLException {
        List<Fournisseur> liste = new ArrayList<>();
        String sql = "SELECT * FROM fournisseur ORDER BY nom";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(extraireFournisseur(rs));
            }
        }
        return liste;
    }

    // Recherche par nom (partiel) ou par identifiant (exact)
    public List<Fournisseur> rechercher(String texte) throws SQLException {
        List<Fournisseur> liste = new ArrayList<>();
        String sql = "SELECT * FROM fournisseur "
                   + "WHERE nom LIKE ? OR CAST(id_fournisseur AS CHAR) = ? "
                   + "ORDER BY nom";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + texte + "%");
            ps.setString(2, texte);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(extraireFournisseur(rs));
                }
            }
        }
        return liste;
    }
}