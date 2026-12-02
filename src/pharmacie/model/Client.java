package pharmacie.model;

public class Client {

    private int idClient;
    private String nom;
    private String telephone;   // peut être null

    // Nouveau client (l'id sera donné par MySQL)
    public Client(String nom, String telephone) {
        this.nom = nom;
        this.telephone = telephone;
    }

    // Client lu dans la base
    public Client(int idClient, String nom, String telephone) {
        this(nom, telephone);
        this.idClient = idClient;
    }

    public int getIdClient() { return idClient; }
    public String getNom() { return nom; }
    public String getTelephone() { return telephone; }

    public void setIdClient(int idClient) { this.idClient = idClient; }
    public void setNom(String nom) { this.nom = nom; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    @Override
    public String toString() {
        return "[" + idClient + "] " + nom + " | " + telephone;
    }
}