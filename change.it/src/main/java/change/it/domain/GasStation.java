package change.it.domain;

/**
 * Represents a gas station point of interest with fuel prices.
 */
public class GasStation extends PointOfInterest {
    private double prezzoDiesel;
    private double prezzoBenzina;

    /**
     * Returns the diesel price.
     * 
     * @return diesel price
     */
    public double getPrezzoDiesel() {
        return prezzoDiesel;

    }

    /**
     * Sets the diesel price.
     * 
     * @param prezzoDiesel diesel price to set
     */
    public void setPrezzoDiesel(double prezzoDiesel) {
        this.prezzoDiesel = prezzoDiesel;

    }

    /**
     * Returns the petrol price.
     * 
     * @return petrol price
     */
    public double getPrezzoBenzina() {
        return prezzoBenzina;
    }

    /**
     * Sets the petrol price.
     * 
     * @param prezzoBenzina petrol price to set
     */
    public void setPrezzoBenzina(double prezzoBenzina) {
        this.prezzoBenzina = prezzoBenzina;
    }
}
