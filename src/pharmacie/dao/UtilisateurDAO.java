package pharmacie.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UtilisateurDAO {

    // Renvoie true si le login et le mot de passe existent dans la base
    public boolean authentifier(String login, String motDePasse) throws SQLException {
        String sql = "SELECT COUNT(*) FROM utilisateur "
                   + "WHERE login = ? AND BINARY mot_de_passe = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, login);
            ps.setString(2, motDePasse);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}