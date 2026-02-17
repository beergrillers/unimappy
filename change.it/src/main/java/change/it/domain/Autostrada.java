package change.it.domain;

/**
 * Represents a highway connection with a toll cost.
 */
public class Autostrada extends Connection {
    private double tollCost;

    // override del metodo getTollCost() della classe Connection
    /**
     * Returns the toll cost for this highway.
     * 
     * @return toll cost
     */
    @Override
    public double getTollCost() {
        return tollCost;
    }

    /**
     * Sets the toll cost for this highway.
     * 
     * @param tollCost toll cost to set
     */
    public void setTollCost(double tollCost) {
        this.tollCost = tollCost;
    }

}
