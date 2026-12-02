package pharmacie;

import pharmacie.dao.MedicamentDAO;
import pharmacie.model.Medicament;

import java.sql.SQLException;
import java.util.List;

public class TestMedicament {

    private static void afficher(String titre, List<Medicament> liste) {
        System.out.println("--- " + titre + " (" + liste.size() + ") ---");
        for (Medicament m : liste) {
            System.out.println(m);
        }
    }

    public static void main(String[] args) {
        MedicamentDAO dao = new MedicamentDAO();

        try {
            afficher("1. Liste complète", dao.listerTous());
            afficher("2. Recherche 'doli'", dao.rechercher("doli"));
            afficher("3. Recherche '3'", dao.rechercher("3"));
            afficher("4. Stock faible", dao.listerStockFaible());

            // 5. Ajouter
            dao.ajouter(new Medicament("Test", 5.0, 1, 1));
            List<Medicament> trouves = dao.rechercher("Test");
            afficher("5. Après ajout", trouves);

            // 6. Modifier
            Medicament test = trouves.get(0);
            test.setPrixUnitaire(9.5);
            dao.modifier(test);
            afficher("6. Après modification", dao.rechercher("Test"));

            // 7. Supprimer
            dao.supprimer(test.getIdMedicament());
            afficher("7. Après suppression", dao.listerTous());

        } catch (SQLException e) {
            System.out.println("❌ Erreur SQL : " + e.getMessage());
        }
    }
}