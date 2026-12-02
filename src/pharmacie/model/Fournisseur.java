package pharmacie.model;

public class Fournisseur {

    private int idFournisseur;
    private String nom;
    private String telephone;   // peut être null
    private String adresse;     // peut être null

    // Nouveau fournisseur (l'id sera donné par MySQL)
    public Fournisseur(String nom, String telephone, String adresse) {
        this.nom = nom;
        this.telephone = telephone;
        this.adresse = adresse;
    }

    // Fournisseur lu dans la base
    public Fournisseur(int idFournisseur, String nom, String telephone, String adresse) {
        this(nom, telephone, adresse);
        this.idFournisseur = idFournisseur;
    }

    public int getIdFournisseur() { return idFournisseur; }
    public String getNom() { return nom; }
    public String getTelephone() { return telephone; }
    public String getAdresse() { return adresse; }

    public void setIdFournisseur(int idFournisseur) { this.idFournisseur = idFournisseur; }
    public void setNom(String nom) { this.nom = nom; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    @Override
    public String toString() {
        return "[" + idFournisseur + "] " + nom + " | " + telephone + " | " + adresse;
    }
}