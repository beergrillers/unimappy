package change.it.domain;

/**
 * Represents a hotel point of interest with average price and star rating.
 */
public class Hotel extends PointOfInterest {
    private int prezzoMedio;
    private int numeroStelle;

    /**
     * Returns the average price per night.
     * 
     * @return average price
     */
    public int getPrezzoMedio() {
        return prezzoMedio;
    }

    /**
     * Sets the average price per night.
     * 
     * @param prezzoMedio average price to set
     */
    public void setPrezzoMedio(int prezzoMedio) {
        this.prezzoMedio = prezzoMedio;
    }

    /**
     * Returns the number of stars rating.
     * 
     * @return star rating
     */
    public int getNumeroStelle() {
        return numeroStelle;
    }

    /**
     * Sets the number of stars rating.
     * 
     * @param numeroStelle star rating to set
     */
    public void setNumeroStelle(int numeroStelle) {
        this.numeroStelle = numeroStelle;
    }
}
