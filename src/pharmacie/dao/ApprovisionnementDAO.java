package pharmacie.dao;

import pharmacie.model.Approvisionnement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ApprovisionnementDAO {

    // Enregistre la réception et augmente le stock. Renvoie le numéro de l'approvisionnement.
    public int enregistrer(int idFournisseur, int idMedicament, int quantite) throws SQLException {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à 0.");
        }

        String sqlAppro = "INSERT INTO approvisionnement (id_fournisseur, id_medicament, quantite) "
                        + "VALUES (?, ?, ?)";
        String sqlStock = "UPDATE medicament SET quantite_stock = quantite_stock + ? "
                        + "WHERE id_medicament = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // 1. L'approvisionnement
                int idAppro;
                try (PreparedStatement ps = conn.prepareStatement(sqlAppro,
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idFournisseur);
                    ps.setInt(2, idMedicament);
                    ps.setInt(3, quantite);
                    ps.executeUpdate();

                    try (ResultSet cles = ps.getGeneratedKeys()) {
                        cles.next();
                        idAppro = cles.getInt(1);
                    }
                }

                // 2. L'augmentation du stock
                try (PreparedStatement ps = conn.prepareStatement(sqlStock)) {
                    ps.setInt(1, quantite);
                    ps.setInt(2, idMedicament);
                    ps.executeUpdate();
                }

                conn.commit();
                return idAppro;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Tous les approvisionnements, du plus récent au plus ancien
    public List<Approvisionnement> listerTous() throws SQLException {
        List<Approvisionnement> liste = new ArrayList<>();
        String sql = "SELECT a.id_approvisionnement, a.date_appro, a.quantite, "
                   + "f.nom AS nom_fournisseur, m.nom AS nom_medicament "
                   + "FROM approvisionnement a "
                   + "JOIN fournisseur f ON f.id_fournisseur = a.id_fournisseur "
                   + "JOIN medicament m ON m.id_medicament = a.id_medicament "
                   + "ORDER BY a.date_appro DESC, a.id_approvisionnement DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(new Approvisionnement(
                    rs.getInt("id_approvisionnement"),
                    rs.getTimestamp("date_appro").toLocalDateTime(),
                    rs.getString("nom_fournisseur"),
                    rs.getString("nom_medicament"),
                    rs.getInt("quantite")
                ));
            }
        }
        return liste;
    }
}