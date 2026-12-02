package pharmacie.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Approvisionnement {

    private int idApprovisionnement;
    private LocalDateTime dateAppro;
    private String nomFournisseur;
    private String nomMedicament;
    private int quantite;

    public Approvisionnement(int idApprovisionnement, LocalDateTime dateAppro,
                             String nomFournisseur, String nomMedicament, int quantite) {
        this.idApprovisionnement = idApprovisionnement;
        this.dateAppro = dateAppro;
        this.nomFournisseur = nomFournisseur;
        this.nomMedicament = nomMedicament;
        this.quantite = quantite;
    }

    public int getIdApprovisionnement() { return idApprovisionnement; }
    public LocalDateTime getDateAppro() { return dateAppro; }
    public String getNomFournisseur() { return nomFournisseur; }
    public String getNomMedicament() { return nomMedicament; }
    public int getQuantite() { return quantite; }

    public String getDateFormatee() {
        return dateAppro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    @Override
    public String toString() {
        return "[" + idApprovisionnement + "] " + getDateFormatee() + " | "
             + nomFournisseur + " | " + nomMedicament + " | +" + quantite;
    }
}