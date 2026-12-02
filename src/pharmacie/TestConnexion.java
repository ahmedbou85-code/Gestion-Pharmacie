package pharmacie;

import pharmacie.dao.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TestConnexion {

    public static void main(String[] args) {
        String sql = "SELECT COUNT(*) FROM medicament";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            System.out.println("✅ Connexion OK : " + rs.getInt(1) + " médicament(s) dans la base.");

        } catch (SQLException e) {
            System.out.println("❌ Erreur : " + e.getMessage());
        }
    }
}