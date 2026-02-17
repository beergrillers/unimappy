package change.it.domain;

/**
 * Abstract base class for points of interest with common properties.
 */
public abstract class PointOfInterest {
    private String name;
    private String description;
    private Location location;

    /**
     * Returns the name of the point of interest.
     * 
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the point of interest.
     * 
     * @param name name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the description of the point of interest.
     * 
     * @return description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the point of interest.
     * 
     * @param description description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the location of the point of interest.
     * 
     * @return location
     */
    public Location getLocation() {
        return location;
    }

    /**
     * Sets the location of the point of interest.
     * 
     * @param location location to set
     */
    public void setLocation(Location location) {
        this.location = location;
    }
}
