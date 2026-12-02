package pharmacie.model;

import java.util.ArrayList;
import java.util.List;

public class Vente {

    private int idClient;
    private List<LigneVente> lignes = new ArrayList<>();

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public List<LigneVente> getLignes() { return lignes; }

    // Si le médicament est déjà dans la vente, on additionne les quantités
    public void ajouterLigne(LigneVente nouvelle) {
        for (LigneVente l : lignes) {
            if (l.getIdMedicament() == nouvelle.getIdMedicament()) {
                l.setQuantite(l.getQuantite() + nouvelle.getQuantite());
                return;
            }
        }
        lignes.add(nouvelle);
    }

    // Quantité déjà dans la vente pour ce médicament (0 s'il n'y est pas)
    public int getQuantiteDe(int idMedicament) {
        for (LigneVente l : lignes) {
            if (l.getIdMedicament() == idMedicament) {
                return l.getQuantite();
            }
        }
        return 0;
    }

    // Le total est calculé : somme des sous-totaux, arrondie à 2 décimales
    public double getTotal() {
        double total = 0;
        for (LigneVente l : lignes) {
            total += l.getSousTotal();
        }
        return Math.round(total * 100) / 100.0;
    }
}