package pharmacie.model;

public class LigneVente {

    private int idMedicament;
    private String nomMedicament;
    private int quantite;
    private double prixUnitaire;   // le prix au moment de la vente

    public LigneVente(int idMedicament, String nomMedicament, int quantite, double prixUnitaire) {
        this.idMedicament = idMedicament;
        this.nomMedicament = nomMedicament;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
    }

    public int getIdMedicament() { return idMedicament; }
    public String getNomMedicament() { return nomMedicament; }
    public int getQuantite() { return quantite; }
    public double getPrixUnitaire() { return prixUnitaire; }

    public void setQuantite(int quantite) { this.quantite = quantite; }

    public double getSousTotal() {
        return quantite * prixUnitaire;
    }
}