package pharmacie;

import pharmacie.dao.StockInsuffisantException;
import pharmacie.dao.VenteDAO;
import pharmacie.model.LigneVente;
import pharmacie.model.Vente;
import pharmacie.model.VenteResume;

import java.sql.SQLException;
import java.util.List;

public class TestListeVentes {

    public static void main(String[] args) {
        VenteDAO dao = new VenteDAO();

        try {
            // On enregistre d'abord une vente (client 2 : Sara El Idrissi)
            Vente v = new Vente();
            v.setIdClient(2);
            v.ajouterLigne(new LigneVente(2, "Doliprane 1000mg", 2, 15.0));
            v.ajouterLigne(new LigneVente(4, "Vitamine C", 1, 18.0));
            int numero = dao.enregistrer(v);
            System.out.println("✅ Vente n° " + numero + " enregistrée.");

            List<VenteResume> ventes = dao.listerTous();
            System.out.println("--- Liste des ventes (" + ventes.size() + ") ---");
            for (VenteResume r : ventes) {
                System.out.println(r);
            }

            System.out.println("--- Détail de la vente n° " + numero + " ---");
            for (LigneVente l : dao.listerLignes(numero)) {
                System.out.println(l.getNomMedicament() + " x" + l.getQuantite()
                    + " à " + l.getPrixUnitaire() + " DH = " + l.getSousTotal() + " DH");
            }

        } catch (SQLException | StockInsuffisantException e) {
            System.out.println("❌ Erreur : " + e.getMessage());
        }
    }
}