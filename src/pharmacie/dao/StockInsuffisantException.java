package pharmacie.dao;

public class StockInsuffisantException extends Exception {

    public StockInsuffisantException(String nomMedicament) {
        super("Stock insuffisant pour : " + nomMedicament);
    }
}