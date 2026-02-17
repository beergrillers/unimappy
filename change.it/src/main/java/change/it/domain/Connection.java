package change.it.domain;

/**
 * Abstract base class representing a connection between two locations.
 * Contains common properties such as start, end, distance, name, and speed
 * limit.
 */
public abstract class Connection {
    private Location start;
    private Location end;
    private double distance;
    private String name;
    private int speedLimit;

    /**
     * Returns the starting location of this connection.
     * 
     * @return start location
     */
    public Location getStart() {
        return start;
    }

    /**
     * Sets the starting location of this connection.
     * 
     * @param start the start location to set
     */
    public void setStart(Location start) {
        this.start = start;
    }

    /**
     * Returns the ending location of this connection.
     * 
     * @return end location
     */
    public Location getEnd() {
        return end;
    }

    /**
     * Sets the ending location of this connection.
     * 
     * @param end the end location to set
     */
    public void setEnd(Location end) {
        this.end = end;
    }

    /**
     * Returns the distance of this connection.
     * 
     * @return distance in kilometers
     */
    public double getDistance() {
        return distance;
    }

    /**
     * Sets the distance of this connection.
     * 
     * @param distance distance in kilometers
     */
    public void setDistance(double distance) {
        this.distance = distance;
    }

    /**
     * Returns the name or identifier of the connection.
     * 
     * @return connection name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name or identifier of the connection.
     * 
     * @param name connection name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the speed limit allowed on this connection.
     * 
     * @return speed limit in km/h
     */
    public int getSpeedLimit() {
        return speedLimit;
    }

    /**
     * Sets the speed limit for this connection.
     * 
     * @param speedLimit speed limit in km/h
     */
    public void setSpeedLimit(int speedLimit) {
        this.speedLimit = speedLimit;
    }

    /**
     * Returns the toll cost for this connection.
     * Default implementation returns zero; override in subclasses if applicable.
     * 
     * @return toll cost
     */
    public double getTollCost() {
        return 0.0;
    }
}