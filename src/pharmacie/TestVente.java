package pharmacie;

import pharmacie.dao.MedicamentDAO;
import pharmacie.dao.StockInsuffisantException;
import pharmacie.dao.VenteDAO;
import pharmacie.model.LigneVente;
import pharmacie.model.Medicament;
import pharmacie.model.Vente;

import java.sql.SQLException;

public class TestVente {

    private static void afficherStocks(MedicamentDAO dao) throws SQLException {
        System.out.println("--- Stocks ---");
        for (Medicament m : dao.listerTous()) {
            System.out.println(m);
        }
    }

    public static void main(String[] args) {
        VenteDAO venteDAO = new VenteDAO();
        MedicamentDAO medicamentDAO = new MedicamentDAO();

        try {
            // Vente 1 : correcte (client 1, Doliprane x3, Ibuprofène x2)
            Vente v1 = new Vente();
            v1.setIdClient(1);
            v1.ajouterLigne(new LigneVente(2, "Doliprane 1000mg", 3, 15.0));
            v1.ajouterLigne(new LigneVente(3, "Ibuprofène 400mg", 2, 22.0));
            int numero = venteDAO.enregistrer(v1);
            System.out.println("✅ Vente n° " + numero + " enregistrée. Total : " + v1.getTotal() + " DH");
            afficherStocks(medicamentDAO);

            // Vente 2 : Ibuprofène x10 alors qu'il en reste 3 -> tout doit être annulé
            Vente v2 = new Vente();
            v2.setIdClient(1);
            v2.ajouterLigne(new LigneVente(2, "Doliprane 1000mg", 5, 15.0));
            v2.ajouterLigne(new LigneVente(3, "Ibuprofène 400mg", 10, 22.0));
            try {
                venteDAO.enregistrer(v2);
            } catch (StockInsuffisantException e) {
                System.out.println("❌ " + e.getMessage());
            }
            afficherStocks(medicamentDAO);

        } catch (SQLException | StockInsuffisantException e) {
            System.out.println("❌ Erreur : " + e.getMessage());
        }
    }
}