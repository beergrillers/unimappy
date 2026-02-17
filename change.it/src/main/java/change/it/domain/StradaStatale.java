package change.it.domain;

/**
 * Represents a state road connection with a number of traffic lights.
 */
public class StradaStatale extends Connection {
    private int semafori;

    /**
     * Returns the number of traffic lights on this road.
     * 
     * @return number of traffic lights
     */
    public int getSemafori() {
        return semafori;
    }

    /**
     * Sets the number of traffic lights on this road.
     * 
     * @param semafori number of traffic lights to set
     */
    public void setSemafori(int semafori) {
        this.semafori = semafori;
    }
}
