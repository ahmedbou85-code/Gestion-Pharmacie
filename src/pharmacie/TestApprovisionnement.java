package pharmacie;

import pharmacie.dao.ApprovisionnementDAO;
import pharmacie.dao.MedicamentDAO;
import pharmacie.model.Approvisionnement;
import pharmacie.model.Medicament;

import java.sql.SQLException;
import java.util.List;

public class TestApprovisionnement {

    private static void afficherStocks(MedicamentDAO dao) throws SQLException {
        System.out.println("--- Stocks ---");
        for (Medicament m : dao.listerTous()) {
            System.out.println(m);
        }
    }

    public static void main(String[] args) {
        ApprovisionnementDAO approDAO = new ApprovisionnementDAO();
        MedicamentDAO medicamentDAO = new MedicamentDAO();

        try {
            // 1. Réception correcte : fournisseur 1, Ibuprofène (id 3), 20 unités
            int numero = approDAO.enregistrer(1, 3, 20);
            System.out.println("✅ Approvisionnement n° " + numero + " enregistré.");
            afficherStocks(medicamentDAO);

            // 2. Médicament inexistant (id 999) : l'erreur est attendue, rien ne doit changer
            try {
                approDAO.enregistrer(1, 999, 5);
            } catch (SQLException e) {
                System.out.println("❌ Erreur attendue : médicament inexistant (code "
                        + e.getErrorCode() + ")");
            }

            // 3. L'historique
            List<Approvisionnement> liste = approDAO.listerTous();
            System.out.println("--- Historique (" + liste.size() + ") ---");
            for (Approvisionnement a : liste) {
                System.out.println(a);
            }

        } catch (SQLException e) {
            System.out.println(" Erreur : " + e.getMessage());
        }
    }
}