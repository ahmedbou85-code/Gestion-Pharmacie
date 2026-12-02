package pharmacie;

import pharmacie.dao.MedicamentDAO;
import pharmacie.dao.StatistiquesDAO;

import java.sql.SQLException;

public class TestStatistiques {

    public static void main(String[] args) {
        StatistiquesDAO stats = new StatistiquesDAO();
        MedicamentDAO medicamentDAO = new MedicamentDAO();

        try {
            System.out.println("Médicaments : " + stats.nombreMedicaments());
            System.out.println("Clients : " + stats.nombreClients());
            System.out.println("Fournisseurs : " + stats.nombreFournisseurs());
            System.out.println("Ventes : " + stats.nombreVentes());
            System.out.println("Chiffre d'affaires : " + stats.chiffreAffaires() + " DH");
            System.out.println("Stocks faibles : " + medicamentDAO.listerStockFaible().size());
        } catch (SQLException e) {
            System.out.println("❌ Erreur SQL : " + e.getMessage());
        }
    }
}