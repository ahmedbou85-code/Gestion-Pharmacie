package pharmacie.dao;
import pharmacie.model.LigneVente;
import pharmacie.model.Vente;
import pharmacie.model.VenteResume;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VenteDAO {

    // Enregistre la vente et diminue le stock. Renvoie le numéro de la vente.
    public int enregistrer(Vente v) throws SQLException, StockInsuffisantException {
        if (v.getLignes().isEmpty()) {
            throw new IllegalArgumentException("La vente doit contenir au moins une ligne.");
        }

        String sqlVente = "INSERT INTO vente (id_client, total) VALUES (?, ?)";
        String sqlStock = "UPDATE medicament SET quantite_stock = quantite_stock - ? "
                        + "WHERE id_medicament = ? AND quantite_stock >= ?";
        String sqlLigne = "INSERT INTO ligne_vente (id_vente, id_medicament, quantite, prix_unitaire) "
                        + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // 1. La vente
                int idVente;
                try (PreparedStatement ps = conn.prepareStatement(sqlVente,
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, v.getIdClient());
                    ps.setDouble(2, v.getTotal());
                    ps.executeUpdate();

                    try (ResultSet cles = ps.getGeneratedKeys()) {
                        cles.next();
                        idVente = cles.getInt(1);
                    }
                }

                // 2. Les lignes et la baisse du stock
                try (PreparedStatement psStock = conn.prepareStatement(sqlStock);
                     PreparedStatement psLigne = conn.prepareStatement(sqlLigne)) {

                    for (LigneVente l : v.getLignes()) {
                        psStock.setInt(1, l.getQuantite());
                        psStock.setInt(2, l.getIdMedicament());
                        psStock.setInt(3, l.getQuantite());
                        if (psStock.executeUpdate() == 0) {
                            throw new StockInsuffisantException(l.getNomMedicament());
                        }

                        psLigne.setInt(1, idVente);
                        psLigne.setInt(2, l.getIdMedicament());
                        psLigne.setInt(3, l.getQuantite());
                        psLigne.setDouble(4, l.getPrixUnitaire());
                        psLigne.executeUpdate();
                    }
                }

                conn.commit();
                return idVente;

            } catch (SQLException | StockInsuffisantException e) {
                conn.rollback();
                throw e;
            }
        }
    }
        // Toutes les ventes, de la plus récente à la plus ancienne
    public List<VenteResume> listerTous() throws SQLException {
        List<VenteResume> liste = new ArrayList<>();
        String sql = "SELECT v.id_vente, v.date_vente, c.nom, v.total "
                   + "FROM vente v "
                   + "JOIN client c ON c.id_client = v.id_client "
                   + "ORDER BY v.date_vente DESC, v.id_vente DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(new VenteResume(
                    rs.getInt("id_vente"),
                    rs.getTimestamp("date_vente").toLocalDateTime(),
                    rs.getString("nom"),
                    rs.getDouble("total")
                ));
            }
        }
        return liste;
    }

    // Les lignes d'une vente, avec le nom des médicaments
    public List<LigneVente> listerLignes(int idVente) throws SQLException {
        List<LigneVente> lignes = new ArrayList<>();
        String sql = "SELECT lv.id_medicament, m.nom, lv.quantite, lv.prix_unitaire "
                   + "FROM ligne_vente lv "
                   + "JOIN medicament m ON m.id_medicament = lv.id_medicament "
                   + "WHERE lv.id_vente = ? "
                   + "ORDER BY m.nom";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idVente);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lignes.add(new LigneVente(
                        rs.getInt("id_medicament"),
                        rs.getString("nom"),
                        rs.getInt("quantite"),
                        rs.getDouble("prix_unitaire")
                    ));
                }
            }
        }
        return lignes;
    }
}