package pharmacie.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class VenteResume {

    private int idVente;
    private LocalDateTime dateVente;
    private String nomClient;
    private double total;

    public VenteResume(int idVente, LocalDateTime dateVente, String nomClient, double total) {
        this.idVente = idVente;
        this.dateVente = dateVente;
        this.nomClient = nomClient;
        this.total = total;
    }

    public int getIdVente() { return idVente; }
    public LocalDateTime getDateVente() { return dateVente; }
    public String getNomClient() { return nomClient; }
    public double getTotal() { return total; }

    public String getDateFormatee() {
        return dateVente.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    @Override
    public String toString() {
        return "[" + idVente + "] " + getDateFormatee() + " | " + nomClient + " | " + total + " DH";
    }
}