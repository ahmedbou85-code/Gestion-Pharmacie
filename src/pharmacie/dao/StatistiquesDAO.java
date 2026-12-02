package pharmacie.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StatistiquesDAO {

    public int nombreMedicaments() throws SQLException {
        return compter("SELECT COUNT(*) FROM medicament");
    }

    public int nombreClients() throws SQLException {
        return compter("SELECT COUNT(*) FROM client");
    }

    public int nombreFournisseurs() throws SQLException {
        return compter("SELECT COUNT(*) FROM fournisseur");
    }

    public int nombreVentes() throws SQLException {
        return compter("SELECT COUNT(*) FROM vente");
    }

    // Somme des totaux enregistrés de toutes les ventes (0 s'il n'y en a aucune)
    public double chiffreAffaires() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM vente";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getDouble(1);
        }
    }

    // Exécute une requête qui renvoie un seul nombre (un COUNT)
    private int compter(String sql) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }
}