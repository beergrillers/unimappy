package change.it.domain;

/**
 * Represents a named location with geographic coordinates.
 */
public class Location {
    private String name;
    private Coordinates coordinates;

    /**
     * Returns the name of the location.
     * 
     * @return location name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the location.
     * 
     * @param name location name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the coordinates of the location.
     * 
     * @return geographic coordinates
     */
    public Coordinates getCoordinates() {
        return coordinates;
    }

    /**
     * Sets the coordinates of the location.
     * 
     * @param coordinates geographic coordinates
     */
    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }
}
