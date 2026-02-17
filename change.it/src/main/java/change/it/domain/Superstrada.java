package change.it.domain;

/**
 * Represents a dual carriageway road connection with length in kilometers.
 */
public class Superstrada extends Connection {
    private double dualCarriagewayKm;

    /**
     * Returns the length of dual carriageway in kilometers.
     * 
     * @return dual carriageway length
     */
    public double getDualCarriagewayKm() {
        return dualCarriagewayKm;
    }

    /**
     * Sets the length of dual carriageway in kilometers.
     * 
     * @param dualCarriagewayKm length to set
     */
    public void setDualCarriagewayKm(double dualCarriagewayKm) {
        this.dualCarriagewayKm = dualCarriagewayKm;
    }
}
