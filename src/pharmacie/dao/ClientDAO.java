
package pharmacie.dao;

import pharmacie.model.Client;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public List<Client> listerTous() throws SQLException {
        List<Client> liste = new ArrayList<>();
        String sql = "SELECT * FROM client ORDER BY id_client";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Client c = new Client(
                    rs.getInt("id_client"),
                    rs.getString("nom"),
                    rs.getString("telephone")
                );
                liste.add(c);
            }
        }
        return liste;
    }

    public List<Client> rechercher(String texte) throws SQLException {
        List<Client> liste = new ArrayList<>();
        String sql = "SELECT * FROM client WHERE nom LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + texte + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Client c = new Client(
                        rs.getInt("id_client"),
                        rs.getString("nom"),
                        rs.getString("telephone")
                    );
                    liste.add(c);
                }
            }
        }
        return liste;
    }

    public void ajouter(Client c) throws SQLException {
        String sql = "INSERT INTO client (nom, telephone) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getTelephone());
            ps.executeUpdate();
        }
    }

    public void modifier(Client c) throws SQLException {
        String sql = "UPDATE client SET nom = ?, telephone = ? WHERE id_client = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getTelephone());
            ps.setInt(3, c.getIdClient());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM client WHERE id_client = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
