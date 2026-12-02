package pharmacie.model;

public class Medicament {

    private int idMedicament;
    private String nom;
    private double prixUnitaire;
    private int quantiteStock;
    private int seuilMinimal;

    // Pour un nouveau médicament (l'id sera donné par MySQL)
    public Medicament(String nom, double prixUnitaire, int quantiteStock, int seuilMinimal) {
        this.nom = nom;
        this.prixUnitaire = prixUnitaire;
        this.quantiteStock = quantiteStock;
        this.seuilMinimal = seuilMinimal;
    }

    // Pour un médicament lu dans la base (l'id existe déjà)
    public Medicament(int idMedicament, String nom, double prixUnitaire,
                      int quantiteStock, int seuilMinimal) {
        this(nom, prixUnitaire, quantiteStock, seuilMinimal);
        this.idMedicament = idMedicament;
    }

    public int getIdMedicament() { return idMedicament; }
    public String getNom() { return nom; }
    public double getPrixUnitaire() { return prixUnitaire; }
    public int getQuantiteStock() { return quantiteStock; }
    public int getSeuilMinimal() { return seuilMinimal; }

    public void setIdMedicament(int idMedicament) { this.idMedicament = idMedicament; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public void setQuantiteStock(int quantiteStock) { this.quantiteStock = quantiteStock; }
    public void setSeuilMinimal(int seuilMinimal) { this.seuilMinimal = seuilMinimal; }

    public boolean estStockFaible() {
        return quantiteStock < seuilMinimal;
    }

    @Override
    public String toString() {
        return "[" + idMedicament + "] " + nom + " | " + prixUnitaire + " DH"
             + " | stock : " + quantiteStock + " (seuil " + seuilMinimal + ")";
    }
}